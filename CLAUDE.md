# AlgaShop

E-commerce em microsserviços (estudo de DDD), com deploy futuro na AWS. Responda em pt-BR.

- Serviço atual: `microservices/ms-algashop-ordering` (pedidos e clientes).
- Testes: dentro do serviço, `./gradlew test`.
- Padrões: use a skill `microservico-ddd`.
- Comentários nos métodos: por enquanto sem; colocar todos no final. Não cobrar nem acrescentar antes disso.
- O hook de commit só consegue sugerir mudanças na skill. No início da conversa e depois de cada commit, leia `~/.claude/skills/microservico-ddd/atualizacao.log` e aplique na skill as sugestões pendentes de padrão, avisando o que mudou.
- Antes de um commit, ofereça a revisão pelo agente `revisor-dominio`.
- Ao decidir um padrão novo que sirva a outros projetos, atualize a skill. O que for só do AlgaShop fica neste arquivo.
