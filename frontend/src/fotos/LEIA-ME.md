# Fotos do site

As fotos `.webp` desta pasta vieram do Wikimedia Commons e já estão prontas: fundo removido, mesma margem, mesma sombra e a mesma luz. O nome do arquivo é o código da peça.

Em `creditos.json` estão o autor, o endereço da foto original, a licença e o que foi mudado. O crédito aparece na página da peça e em "Créditos das fotos", porque as licenças pedem. A foto recortada continua com a licença da original.

`pc-montado.webp` e `entrar.webp` são fotos inteiras. A primeira é o PC que acende na página inicial, no montador e no orçamento; a segunda fica no login.

- `pc-desligado.webp` é a mesma foto do PC com as luzes apagadas por edição, e `pc-reflexo.webp` é a luz dele na bancada. `pc-ondas.webp` traz cada luz dele em mais duas cores, com as posições em `montador/ondas.js`. As três saíram de `pc-montado.webp`: se ele mudar, elas mudam junto, e os lugares das peças em `montador/lugares.js` também.
- Os finais `-1200` e `-600` são a mesma foto menor, para telas menores.
- A pasta `vagas` tem o recorte claro de cada tipo de peça, que aparece no lugar da que ainda falta. Cada um saiu da foto de uma peça desta pasta.

## Usar uma foto sua

1. Crie a pasta `minhas` aqui dentro.
2. Salve nela a foto com o **código da peça** no nome, por exemplo `minhas/gigabyte-rtx-2060.jpg`.

Ela passa na frente da foto do Commons e aparece sem crédito.

- O código está em `/api/pecas` e no endereço da página da peça.
- Formatos: jpg, png, webp ou avif.
- Fica melhor sem fundo, em png ou webp, com 1200 x 900 pixels e uma folga em volta.
- Use fotos suas ou que você tenha permissão para usar.

## Trocar ou acrescentar uma foto do Commons

1. Salve a foto aqui como `<código da peça>.webp`, com 1200 x 900 pixels e fundo transparente.
2. Acrescente a peça em `creditos.json`, com o autor, a página, a licença e o que você mudou.
3. Se a foto não for exatamente da peça, ou mostrar algo que não vem com ela, diga isso em `nota`. A frase aparece junto do crédito.

Peça sem foto mostra a imagem do modelo 3D, que fica em `frontend/public/pecas`, com o aviso "Imagem ilustrativa".
