# Escopo de hospedagem e Cloudflare

**Status:** proposta; não cria recursos nem conecta o GitHub à conta Cloudflare.

## Decisão para o MVP

O aplicativo é um app Android e seus dados ficam no aparelho. Cloudflare não é necessário para executar o MVP: não hospeda o runtime nativo Android e não deve receber os dados de tarefas, valores ou da criança nesta fase.

O primeiro artefato de instalação pode ser compartilhado por uma GitHub Release do repositório. Se for necessário um site informativo/download, ele pode ser um site estático separado, sem API e sem dados pessoais. A documentação da Cloudflare hoje recomenda Workers Static Assets para novos sites estáticos; Pages continua disponível e dá suporte a builds conectados ao GitHub e URLs de preview. Avaliar qual caminho está vigente quando houver um site a publicar.

## Uso opcional de Cloudflare no futuro

### Site público

- Página estática com apresentação, privacidade, instruções e link para releases.
- Não incluir painel de família nem dados de criança no site público.
- Publicar por integração com GitHub somente após revisar as permissões concedidas ao app Cloudflare.
- Não armazenar chave de API ou token no repositório; usar secrets/configuração protegida do deploy.

### Serviço para a V2 multiaparelho

Se o escopo V2 confirmar sincronização entre aparelhos, avaliar:

- **Cloudflare Worker** como API autenticada e validação das regras do lado servidor.
- **D1** para perfis mínimos, vínculos de dispositivos, tarefas, ocorrências, ciclos e recibos de sincronização. D1 é relacional e oferece plano Free com cotas; verificar limites e preço novamente antes do deploy.
- **R2** apenas se aparecer um requisito real para guardar arquivos de backup/exportação. Não usar R2 para dados estruturados que cabem no D1.
- Fila de sincronização offline no Android, identificadores idempotentes e política explícita de conflitos.

Cloudflare Access é voltado a proteger aplicações e recursos com identidade de organização; não assumir que substitui uma solução de autenticação de consumidores para pais e crianças. A identidade e o pareamento entre aparelhos precisam de desenho próprio e revisão antes de implementação.

## Privacidade e segurança para o escopo futuro

- Coletar o mínimo de dados; evitar nome legal, endereço, localização, escola, imagens ou data de nascimento da criança.
- Definir autenticação e autorização de responsável, vínculo de dispositivo, revogação, exclusão da conta/dados e recuperação antes de sincronizar qualquer dado.
- Usar TLS, validação de propriedade por família em toda requisição, limites contra abuso, logs sem conteúdo pessoal e segredos fora do Git.
- Verificar obrigações de privacidade infantil e consentimento parental aplicáveis antes de lançar um serviço multiusuário.
- Não enviar dados reais de criança a APIs de modelos, observabilidade ou analytics.

## Custos e limites a rever

As cotas e preços mudam. Como referência no momento desta proposta, as páginas oficiais listam Workers Free com cota diária de requisições e D1 Free com limites de leituras, escritas e armazenamento; planos pagos e excedentes têm cobrança própria. Não tratar “grátis” como ilimitado nem aprovar custos futuros sem revisar as páginas atualizadas:

- [Workers pricing](https://developers.cloudflare.com/workers/platform/pricing/)
- [D1 pricing](https://developers.cloudflare.com/d1/platform/pricing/)
- [R2 pricing](https://developers.cloudflare.com/r2/pricing/)
- [Cloudflare Pages e recomendações de deploy](https://developers.cloudflare.com/pages/)

## Não fazer no MVP

- Criar D1, Worker, R2 bucket, domínio, token, secret, conta de usuário ou ambiente de produção.
- Configurar CI/CD com credenciais Cloudflare.
- Sincronizar dados locais ou colocar valores de mesada em serviço de terceiros.

Qualquer deploy Cloudflare é uma decisão futura, com estimativa de custo, desenho de autenticação, privacidade e revisão de permissões antes de conceder acesso à conta do usuário.
