# Contronect

Contronect transforma o celular em um console de duas telas: o jogo/app roda no celular, a imagem aparece na TV e o celular funciona como controle.

> **Importante:** este repositório ainda contém a implementação antiga de controle remoto Android TV. Ela não corresponde ao produto descrito abaixo e não deve ser apresentada como uma versão funcional do Contronect. A migração para a arquitetura de transmissão/segunda tela está em andamento.

## Experiência desejada

1. Abrir o Contronect em modo retrato.
2. Ver os aplicativos instalados no celular, com ícones e nomes.
3. Tocar em um aplicativo/jogo para iniciá-lo.
4. Conectar à TV com o fluxo guiado mais simples possível: descoberta automática na rede local e pareamento por QR code/código.
5. A TV exibe a imagem transmitida em tela cheia.
6. O celular passa para modo paisagem e exibe os controles apropriados.
7. Sair da sessão retorna à biblioteca em modo retrato.

Não deve ser necessário digitar IP, configurar portas ou instalar um segundo APK na TV para o fluxo padrão.

## Arquitetura escolhida

- **Android:** biblioteca de apps instalados, abertura do app escolhido, captura de tela autorizada pelo Android (MediaProjection), interface de controle e transmissão local.
- **TV:** receptor web aberto no navegador, sem instalação de aplicativo na televisão.
- **Transporte:** conexão local na mesma rede, com descoberta automática e sessão de baixa latência. A implementação deve priorizar WebRTC para mídia em tempo real.
- **Pareamento:** QR code/código curto, com instruções visuais e validação antes de transmitir.
- **Controles:** layouts configuráveis de gamepad/touch. A compatibilidade será informada por jogo; não se deve prometer controle universal.

## Permissões e limites reais do Android

- O Android exige consentimento do usuário para captura de tela via MediaProjection. O Contronect deve explicar o pedido e iniciar a transmissão somente após autorização.
- Para exibir controles sobre outro aplicativo, pode ser necessária a permissão de sobreposição. A injeção de gestos em jogos pode exigir um serviço de acessibilidade habilitado pelo usuário e não funciona igualmente em todos os jogos.
- Alguns apps bloqueiam captura de tela ou conteúdo protegido; nesses casos a transmissão pode aparecer preta ou ser recusada.
- O navegador da TV precisa suportar o receptor de mídia usado. Se não suportar, o app deve explicar uma alternativa simples e compatível.
- A transmissão é do conteúdo que o Android permitir capturar; não existe uma API universal para capturar apenas qualquer app sem as restrições do sistema.

## Requisitos de experiência

- Retrato na biblioteca; paisagem somente durante a sessão de controle.
- Descoberta automática e pareamento guiado, sem campos técnicos na configuração comum.
- Botões grandes, instruções curtas e mensagens de erro que expliquem como resolver.
- Sem nuvem: mídia e comandos devem permanecer na rede local.
- Não exibir recursos como prontos antes de estarem implementados e testados em aparelho e TV reais.

## Build

O workflow atual ainda compila a base antiga de Android TV Remote. Ele não é uma versão instalável que implemente a experiência de segunda tela descrita aqui. O APK só deve ser divulgado como Contronect funcional depois da migração e dos testes de transmissão, pareamento, controles e rotação.

## Histórico da base antiga

A implementação anterior veio do submódulo https://github.com/theharisshah/androidremote. Ela implementa controle remoto de Android TV e não realiza transmissão de jogos/apps do celular para a televisão.
