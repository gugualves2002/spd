# Solução para o Erro do Dev Server

Se você encontrar o erro:
```
Invalid options object. Dev Server has been initialized using an options object 
that does not match the API schema.
 - options.allowedHosts[0] should be a non-empty string.
```

## Solução 1: Criar arquivo .env

Crie um arquivo `.env` na pasta `frontend/` com o seguinte conteúdo:

```
REACT_APP_API_URL=http://localhost:8081/api
DANGEROUSLY_DISABLE_HOST_CHECK=true
WDS_SOCKET_HOST=localhost
WDS_SOCKET_PORT=3000
```

## Solução 2: Usar variável de ambiente no PowerShell

Execute o comando de start com a variável de ambiente:

```powershell
$env:DANGEROUSLY_DISABLE_HOST_CHECK="true"; npm start
```

## Solução 3: Atualizar react-scripts

Se o problema persistir, tente atualizar o react-scripts:

```bash
npm install react-scripts@latest
```

## Solução 4: Limpar cache e reinstalar

```bash
npm cache clean --force
rm -rf node_modules
npm install
```

Depois tente iniciar novamente com `npm start`.


