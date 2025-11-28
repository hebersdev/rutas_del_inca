SET @email_usuario = 'tu_email@ejemplo.com';

INSERT INTO usuario_roles (usuario_id, role_id)
SELECT u.id_usuario, 1
FROM usuarios u
WHERE u.email = @email_usuario
  AND NOT EXISTS (
    SELECT 1 FROM usuario_roles ur 
    WHERE ur.usuario_id = u.id_usuario AND ur.role_id = 1
  );

SELECT u.id_usuario, u.nombre, u.email, r.name as rol
FROM usuarios u
JOIN usuario_roles ur ON u.id_usuario = ur.usuario_id
JOIN roles r ON ur.role_id = r.id
WHERE u.email = @email_usuario;
