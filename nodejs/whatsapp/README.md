# WhatsApp Bot

## Modos de execução

O bot possui dois modos de recebimento de mensagens:

### Produção

```bash
npm run start
```

Processa somente mensagens privadas. Mensagens recebidas em grupos são ignoradas.

Esse é também o comportamento padrão quando o bot é iniciado diretamente pelo Node.js ou pelo Docker.

### Desenvolvimento

```bash
npm run dev
```

Habilita temporariamente o processamento de mensagens em grupos.

Nesse modo:

- Mensagens privadas são ignoradas.
- Somente grupos cadastrados em `data/allowed-groups.txt` são aceitos.
- Somente participantes cadastrados em `data/allowed-users.txt` são aceitos.
- Se qualquer arquivo estiver ausente ou não puder ser lido, mensagens de grupos não serão processadas.

A habilitação dos grupos é feita por argumento de inicialização, não por variável de ambiente.

## Autorização de grupos

Os arquivos de autorização devem ser criados dentro do diretório `data/`, na raiz do projeto WhatsApp.

### `data/allowed-users.txt`

Contém os números de telefone autorizados a enviar mensagens nos grupos habilitados.

Um identificador por linha. Aceita números ou JIDs individuais.

Exemplo:

```text
# Participantes autorizados
554599999999
5545998765432@s.whatsapp.net
```

### `data/allowed-groups.txt`

Contém os JIDs dos grupos autorizados.

Um grupo por linha.

Exemplo:

```text
# Grupos autorizados
120363435582115684@g.us
120363435582115685@g.us
```

Linhas vazias e comentários iniciados por `#` são ignorados.

**Importante:** os arquivos ficam no diretório `data/`, que é ignorado pelo Git. Não versione números de telefone ou
identificadores reais de grupos.
