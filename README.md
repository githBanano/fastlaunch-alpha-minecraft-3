# Contronect

Contronect está sendo reconstruído como um console de duas telas: o jogo roda no celular, a imagem deve chegar à TV e o celular funciona como controle.

## Aplicativos separados

- **Contronect Mobile** (`:mobile`): biblioteca de aplicativos do telefone, abertura de apps e fluxo de autorização de captura de tela.
- **Contronect TV** (`:tv`): aplicativo receptor para Android TV/Google TV, em paisagem.

## Estado atual

Esta é uma base inicial de interface e estrutura Gradle. A biblioteca do telefone enumera os apps lançadores e permite abri-los. O APK da TV abre em paisagem e mostra o estado do receptor.

**Ainda não implementado:** captura contínua com MediaProjection, codificação de vídeo, transporte de baixa latência, descoberta/pareamento automático, decodificação na TV e controles que enviam toques ao jogo. Portanto, os APKs desta etapa ainda não fazem espelhamento nem funcionam como gamepad. Não os trate como versão final.

## Compilar

O GitHub Actions executa `gradle assembleDebug` e publica o artefato `Contronect-APKs`, contendo os APKs de `mobile` e `tv`.

## Requisitos técnicos

A captura exige consentimento explícito do Android por MediaProjection. Para controlar outros apps, pode ser necessária uma AccessibilityService habilitada pelo usuário; nem todo jogo aceita injeção de gestos. Apps que bloqueiam captura podem aparecer pretos. Os dois dispositivos precisam estar na mesma rede local.
