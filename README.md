# Contronect

Console de duas telas: o jogo roda no celular e a tela pode ser exibida na TV, enquanto o telefone serve como dispositivo de controle.

## APKs

- `:mobile` — Contronect Mobile: lista apps lançadores, solicita permissão MediaProjection e publica a captura da tela na rede local.
- `:tv` — Contronect TV: descobre automaticamente serviços Contronect na rede local e abre o fluxo de vídeo em tela cheia.

## O que já está implementado nesta versão

- Dois aplicativos Android separados (celular e Android TV).
- Biblioteca de aplicativos lançáveis no celular.
- Captura da tela via MediaProjection, com autorização do Android.
- Servidor HTTP local com stream multipart MJPEG.
- Anúncio do celular via Android NSD/DNS-SD.
- Descoberta de celulares e seleção na interface da TV.
- Receptor em tela cheia.
- Workflow GitHub Actions para compilar os dois APKs.

## O que ainda falta

- Controles virtuais no celular e envio de toques/gestos para jogos (AccessibilityService e compatibilidade por jogo).
- Tela de sessão e rotação do celular para paisagem sem depender da orientação escolhida pelo jogo.
- Pareamento com QR code e proteção/autenticação da sessão.
- Melhorar latência/qualidade: a versão atual usa MJPEG local, não WebRTC; qualidade e fluidez dependem do Wi-Fi e do aparelho.
- Testes físicos em diferentes celulares e Android TVs.

Não é correto apresentar a versão atual como um console completo enquanto esses itens não estiverem concluídos. A captura pode ser bloqueada por apps protegidos; nesse caso a TV pode mostrar uma tela preta. Ambos os aparelhos precisam estar na mesma rede local.

## Build

O workflow **Contronect APKs** publica o artefato `Contronect-APKs` quando a compilação termina com sucesso.
