# Roteiro de implementação

Já realizado
- Criar o banco PostgreSQL e preparar os scripts em database/.
- Implementar as rotas de listagem, busca por ID, cadastro e atualização de produtos.
- Conferir no Postman que GET /api/produtos retorna 200 OK com [] quando o catálogo está vazio.
- Documentar a decisão de arquitetura, o caso de uso de listagem e seu diagrama de sequência.
  
- Próximas etapas
1. Validar o login e as permissões por perfil, incluindo os cenários 401 e 403.
2. Validar o cadastro e a atualização de produtos com as permissões esperadas e registrar as evidências.
3. Atualizar o README principal com os comandos e as configurações já verificados.
4. Preparar o Docker Compose depois da validação local.