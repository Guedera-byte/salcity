// SalCity - cadastro de usuário (POST /api/auth/register)
//
// Abre o banco SQLite do servidor e grava a conta em "usuario" e os aceites
// em "consentimento", na MESMA transação (ou grava tudo, ou nada).
// A senha é guardada somente como hash bcrypt.
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import Database from 'better-sqlite3';
import bcrypt from 'bcryptjs';

// Este arquivo fica em backend/src/routes/; a pasta do backend é duas acima.
const RAIZ = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..', '..');
const DB_PATH = process.env.DB_PATH || path.join(RAIZ, 'db', 'salcity.db');
const REGEX_EMAIL = /^[^@\s]+@[^@\s]+\.[^@\s]+$/;
const MIN_SENHA = 8;
const MAX_SENHA = 72; // limite do bcrypt

const db = new Database(DB_PATH);
db.pragma('foreign_keys = ON');   // sem isso, FKs e ON DELETE CASCADE não funcionam
db.pragma('busy_timeout = 5000');
db.exec(fs.readFileSync(path.join(RAIZ, 'db', 'schema.sql'), 'utf8')); // idempotente

const inserirUsuario = db.prepare('INSERT INTO usuario (nome, email, senha_hash) VALUES (?, ?, ?)');
const inserirConsentimento = db.prepare(
  'INSERT INTO consentimento (usuario_id, tipo, versao_documento) VALUES (?, ?, ?)');

const gravarCadastro = db.transaction((nome, email, hash, versao) => {
  const id = Number(inserirUsuario.run(nome, email, hash).lastInsertRowid);
  inserirConsentimento.run(id, 'TERMOS_USO', versao);
  inserirConsentimento.run(id, 'POLITICA_PRIVACIDADE', versao);
  return id;
});

function falha(status, mensagem) {
  return Object.assign(new Error(mensagem), { status });
}

// Recebe o JSON do app e devolve { id }. Em caso de problema lança erro com "status".
export async function registrarUsuario(body) {
  const b = body && typeof body === 'object' ? body : {};
  const nome = typeof b.nome === 'string' ? b.nome.trim() : '';
  const email = typeof b.email === 'string' ? b.email.trim().toLowerCase() : '';
  const senha = typeof b.senha === 'string' ? b.senha : '';
  const versao = typeof b.versaoDocumentos === 'string' ? b.versaoDocumentos.trim() : '';

  if (nome.length < 1 || nome.length > 120) throw falha(400, 'Informe o nome (até 120 caracteres).');
  if (email.length > 254 || !REGEX_EMAIL.test(email)) throw falha(400, 'E-mail inválido.');
  if (senha.length < MIN_SENHA) throw falha(400, 'A senha deve ter pelo menos 8 caracteres.');
  if (senha.length > MAX_SENHA) throw falha(400, 'A senha deve ter no máximo 72 caracteres.');
  if (b.aceitouTermos !== true || !versao || versao.length > 20) {
    throw falha(400, 'É preciso aceitar os Termos de Uso e a Política de Privacidade.');
  }

  try {
    const hash = await bcrypt.hash(senha, 12);
    return { id: gravarCadastro(nome, email, hash, versao) };
  } catch (error) {
    if (error?.code === 'SQLITE_CONSTRAINT_UNIQUE') throw falha(409, 'Este e-mail já está cadastrado.');
    throw error; // vira 500 no servidor
  }
}