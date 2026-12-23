# Escopo técnico do MVP — Mesada Mirim

**Status:** proposta para revisão; ainda não define nem implementa uma stack específica.

## Objetivo

Traduzir o escopo funcional do MVP em requisitos técnicos para o aplicativo Android. O MVP deve funcionar no aparelho da criança, sem depender de internet, login ou serviço de backend.

## Limites da arquitetura

- Aplicativo Android instalável; Android é o único alvo da primeira versão.
- A interface, as regras de negócio e a persistência devem ficar separadas para permitir evolução e testes independentes.
- Persistência local transacional em banco estruturado. SQLite é a opção inicial a avaliar; escolha final entre Kotlin nativo e Flutter deve ser justificada antes da implementação.
- Nenhum serviço Cloudflare, API externa, autenticação, analytics, sincronização ou notificação remota é necessário para o MVP.
- A remoção ou reinstalação do aplicativo pode remover os dados locais. Backup/exportação fica fora do MVP e deve ser explicitado na experiência inicial.

## Dados mínimos

### Configuração

- `cycle_type`: semanal ou mensal.
- `cycle_start_day`: dia da semana, quando semanal.
- `current_cycle_start` e `current_cycle_end`.
- `cycle_ceiling_cents`: teto em centavos inteiros.
- Apelido opcional, sem nome legal, e sem exigir data de nascimento.

### Tarefa

- Identificador local estável.
- Nome, identificador de ícone interno, valor em centavos.
- Regra de recorrência (avulsa, diária, dias selecionados ou semanal).
- Estado ativa/inativa e vigência da configuração.

### Ocorrência e ciclo

- Uma ocorrência por tarefa e data prevista, com estado pendente/concluída/não feita.
- Guardar o valor vigente na ocorrência quando concluída; mudanças futuras não reescrevem ocorrências já concluídas.
- Ciclo fechado com período, total calculado e pagamento pendente/pago.
- Chave única para impedir que uma mesma ocorrência seja creditada duas vezes.

## Regras técnicas

- Guardar dinheiro como inteiro em centavos; nunca usar ponto flutuante para o cálculo.
- Atualizar ocorrência e total dentro de transação local para não deixar marcação e saldo inconsistentes.
- Calcular o máximo configurado do ciclo pelas ocorrências possíveis e impedir gravação quando passar do teto.
- Ao editar uma tarefa durante o ciclo, manter os créditos históricos e aplicar a nova configuração somente às ocorrências futuras.
- Ao abrir o app, detectar e fechar todos os ciclos vencidos, mesmo após vários dias sem abrir. Cada ocorrência pendente que ficou para trás vira não feita e vale zero.
- A operação de fechamento precisa ser idempotente: abrir o app de novo não cria ciclos duplicados nem duplica pagamento.
- Datas e limites do ciclo usam o calendário local do dispositivo. A implementação deve documentar como trata horário de verão e mudanças de fuso; não depender de um serviço em segundo plano para fechar ciclo.
- Não armazenar tokens de API, credenciais ou identificadores externos.

## Fluxo técnico de telas

1. Configuração inicial do teto, tipo do ciclo e tarefas.
2. Tela diária da criança, com tarefas previstas, marcação e progresso.
3. Configurações protegidas por um gesto simples do responsável, sem criar conta; o método de proteção fica a validar durante protótipo.
4. Histórico dos ciclos fechados e controle manual Pago/Pendente.

## Requisitos de qualidade

- Funcionar sem rede e persistir marcações confirmadas ao encerrar/reabrir.
- Interface com textos curtos, controles amplos e suporte a tamanhos de tela Android comuns.
- Manter navegação acessível: não depender somente de cor para indicar tarefa feita ou estado de pagamento.
- Permitir migrações versionadas do banco local.
- Cobrir regras de calendário, teto, edição de tarefas, idempotência e fechamento com testes unitários; cobrir persistência com testes de integração locais.
- Fornecer passos reproduzíveis para compilar e instalar uma versão de desenvolvimento em Android.

## Proposta de sequência de implementação

1. Apresentar comparação curta entre Flutter/SQLite e Kotlin/Room e confirmar a stack.
2. Implementar e testar regras puras de dinheiro, recorrência e ciclos.
3. Implementar persistência local e configuração inicial.
4. Implementar telas infantis e registro de ocorrência.
5. Implementar histórico/pagamento e fechamento recuperável.
6. Gerar APK de desenvolvimento e documentar instalação manual.

## Não incluído

Backend, Cloudflare, conta, transferência bancária, aprovação de tarefas, sincronização, multiaparelho, backup externo, Play Store, anúncios e coleta de telemetria.

## Relação com o escopo de produto

Os requisitos funcionais de referência estão em [`escopo-mvp.md`](escopo-mvp.md). As propostas de hospedagem e de evolução multiaparelho devem ser revistas separadamente antes de entrarem no MVP.
