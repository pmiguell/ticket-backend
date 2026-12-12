# 0001. Começar com um monolito modular em camadas

- **Data:** 12/12/2026

## Contexto

O projeto é uma API de venda de ingressos, desenvolvida por uma pessoa, em tempo parcial e sem orçamento. O domínio ainda está sendo descoberto, e não há demanda real de escala.

O ponto mais crítico é impedir que o mesmo lugar seja vendido duas vezes. Isso exige consistência entre lugar, reserva e pedido.

## Decisão

A aplicação será um único serviço, com um único banco PostgreSQL, organizado por módulos (`catalogo`, `reserva`, `pagamento`, `usuario`). Cada módulo terá suas camadas de controller, service e repository.

Regras para manter a separação:

- Um módulo acessa outro apenas pelos services públicos dele, nunca pelos repositories.
- Entidades JPA não são expostas na API; usamos DTOs.

## Alternativas consideradas

| Alternativa | Por que não agora |
|---|---|
| Camadas sem módulos | Mais simples no início, mas as dependências tendem a se misturar |
| Microsserviços | Adiciona rede, deploys separados e consistência distribuída antes de haver necessidade |
| Hexagonal em tudo | Mais interfaces e mapeamentos do que o problema pede hoje |

## Consequências

**Ganhos**

- Desenvolvimento, testes e execução local mais simples.
- Transações do banco garantem a consistência da reserva.
- Limites entre módulos facilitam extrair um serviço depois.

**Custos**

- Todo o sistema é publicado e escalado junto.
- Uma falha grave pode derrubar todas as funcionalidades.
- A separação entre módulos depende de disciplina e revisão.

## Quando revisar

Ao iniciar a fase de microsserviços, ou antes, se um módulo precisar escalar ou ser publicado de forma independente.