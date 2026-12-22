// Privacy notice. {controller}, {contact}, {processors} and {hours} come from the server.
export default [
  { title: "Quem é responsável", text: ["{controller}. Contato: {contact}"] },
  { title: "Que dados usamos", text: [
    "O nome ou apelido que você escreve, o personagem escolhido e as jogadas. Você não precisa usar o seu nome verdadeiro.",
    "Um código secreto, criado ao acaso, que liga o seu navegador ao seu lugar na partida.",
    "Não pedimos e-mail nem cadastro, e não usamos publicidade, estatísticas de visita ou rastreamento. Como em qualquer site, o servidor recebe o seu endereço IP para poder responder."] },
  { title: "Para que servem", text: [
    "O nome, as jogadas e o código servem para a partida funcionar, que é o serviço que você pede (art. 6.1.b do GDPR).",
    "Guardar no seu navegador as partidas recentes e o idioma serve para você continuar depois. Isso só acontece com o seu consentimento (art. 6.1.a), que você pode retirar quando quiser.",
    "O endereço IP é tratado para manter o site seguro e funcionando (art. 6.1.f)."] },
  { title: "Por quanto tempo", text: [
    "A partida é apagada {hours} horas depois de iniciada, com os nomes e as jogadas.",
    "No navegador, os dados de uma partida vencida são apagados na sua próxima visita. O idioma e a sua resposta sobre esta escolha ficam por até seis meses.",
    "Sem o seu consentimento, os dados da partida ficam só na aba aberta. A única coisa que permanece é a sua resposta, para não perguntarmos de novo a cada visita."] },
  { title: "Quem pode ver", text: ["Os outros jogadores da partida, e quem tiver o código dela, veem o nome que você escreveu."] },
  { title: "Quem trata os dados para nós", needs: "processors", text: [
    "{processors}. Alguns desses fornecedores podem tratar os dados fora da União Europeia."] },
  { title: "Vídeo do YouTube", text: [
    "O vídeo das regras só é carregado quando você clica nele. Nesse momento o YouTube (Google) recebe o seu endereço IP e pode guardar dados no seu navegador, de acordo com a política de privacidade dele. Se não clicar, nada é enviado ao YouTube."] },
  { title: "Seus direitos", text: [
    "Você pode pedir acesso, correção, exclusão, limitação ou uma cópia dos seus dados, e se opor ao uso deles, pelo contato acima. Também pode reclamar à autoridade de proteção de dados do seu país."] },
];
