# Gole: controle de água para Android

Funciona no Android 8 ou mais novo, sem internet e sem cadastro. Os dados ficam só no aparelho.

## Gerar o APK pelo GitHub (sem instalar nada)

1. Crie uma conta em github.com e um repositório novo e vazio. Deixe-o **público** se quiser baixar o APK direto no celular, sem entrar na conta.
2. Descompacte este projeto. No repositório, clique em **uploading an existing file** e arraste **o conteúdo** da pasta `Gole`, não a pasta em si. A pasta `.github` precisa ir junto (no Mac, ela aparece com Cmd + Shift + ponto).
3. Clique em **Commit changes**. A aba **Actions** mostra o andamento, que leva alguns minutos.
4. Quando terminar, abra **Releases** na página do repositório e baixe o arquivo `Gole.apk`.

Se a aba Actions não mostrar nada, a pasta `.github` não foi enviada: crie o arquivo `.github/workflows/gerar-apk.yml` pelo botão **Add file** e cole o conteúdo do arquivo de mesmo nome.

## Gerar o APK pelo Android Studio

1. Abra a pasta `Gole` no Android Studio e espere a sincronização terminar.
2. No menu **Build**, escolha a opção de gerar APK.
3. O arquivo sai em `app/build/outputs/apk/`.

Pela linha de comando, com o Android SDK instalado: `./gradlew assembleRelease`.

## Instalar no celular

Toque no arquivo `Gole.apk` e permita a instalação de fontes desconhecidas quando o Android pedir. Abra o app, toque em **Ativar lembretes** e aceite as notificações. Em **Ajustes**, use **Testar notificação agora**.

Se os lembretes atrasarem, permita o horário exato em **Ajustes**. Em alguns celulares (Xiaomi, Samsung, Motorola), também pode ser preciso deixar o Gole sem restrição de bateria.

## Onde mexer

- Telas, textos e cores: `app/src/main/assets/index.html`
- Regras dos lembretes: `Scheduler.java` e `ReminderTimes.java`
- Texto e botões da notificação: `Notifier.java`
- Nome do app: `app/src/main/res/values/strings.xml`

## Antes de publicar na Play Store

O arquivo `app/pessoal.keystore` é uma chave de uso pessoal, com senha conhecida. Ela serve para instalar e atualizar o app no seu celular. Para a loja, crie uma chave própria e guarde-a fora do projeto.

A fonte Baloo 2 usa a licença SIL Open Font (`app/src/main/assets/LICENCA-fonte-Baloo2.txt`).
