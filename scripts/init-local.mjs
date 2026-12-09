import { randomBytes } from 'node:crypto';
import { writeFileSync, readFileSync, appendFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
const target = fileURLToPath(new URL('../.env', import.meta.url));
const variables = ['POSTGRES_PASSWORD', 'KEYCLOAK_DB_PASSWORD', 'KEYCLOAK_ADMIN_PASSWORD', 'LPE_MEMBER_PASSWORD', 'LPE_MODERATOR_PASSWORD', 'USERS_POSTGRES_PASSWORD'];
const content = '# Développement local uniquement. Ne pas versionner.\n' + variables.map(name => `${name}=${randomBytes(24).toString('base64url')}`).join('\n') + '\n';
try {
  writeFileSync(target, content, { flag: 'wx', mode: 0o600 });
  console.log('.env créé avec des mots de passe aléatoires. Consultez-le localement pour les comptes membre et moderateur.');
} catch (error) {
  if (error.code === 'EEXIST') {
    const existing = readFileSync(target, 'utf8');
    const missing = variables.filter(name => !new RegExp(`^\\s*${name}\\s*=`, 'm').test(existing));
    if (missing.length) appendFileSync(target, '\n' + missing.map(name => `${name}=${randomBytes(24).toString('base64url')}`).join('\n') + '\n');
    console.log(`.env conservé ; ${missing.length} variable(s) manquante(s) ajoutée(s). Aucun mot de passe existant modifié.`);
  }
  else throw error;
}
