-- Match the exact stored bcrypt hashes from V4/V5 by fingerprint and role.
-- Staff accounts whose password was changed have a different hash.
UPDATE users AS account
SET active = FALSE,
    password = '!',
    deactivation_reason = COALESCE(account.deactivation_reason, 'Credencial de instalación retirada')
FROM roles AS role,
(VALUES
    ('RECEPCIONISTA', 'e5ef96a2bab7d62342c87438f403fb8486a28fc977ee66d5de12968fb9329c1c'),
    ('ADMINISTRADOR', '1d0bd25ac749b152aa50a76ccce108b5afef6ad6889fa89579979211dfb3db69')
) AS seed(role_name, password_fingerprint)
WHERE account.role_id = role.id
  AND role.name = seed.role_name
  AND encode(sha256(convert_to(account.password, 'UTF8')), 'hex') = seed.password_fingerprint;
