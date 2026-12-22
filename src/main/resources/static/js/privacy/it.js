// Privacy notice. {controller}, {contact}, {processors} and {hours} come from the server.
export default [
  { title: "Chi è il titolare", text: ["{controller}. Contatto: {contact}"] },
  { title: "Quali dati usiamo", text: [
    "Il nome o soprannome che scrivi, il personaggio scelto e le mosse. Non serve usare il tuo vero nome.",
    "Un codice segreto, creato a caso, che collega il tuo browser al tuo posto nella partita.",
    "Non chiediamo e-mail né registrazione, e non usiamo pubblicità, statistiche di visita o tracciamento. Come per qualsiasi sito, il server riceve il tuo indirizzo IP per poter rispondere."] },
  { title: "A cosa servono", text: [
    "Il nome, le mosse e il codice servono a far funzionare la partita, cioè il servizio che chiedi (art. 6.1.b del GDPR).",
    "Conservare nel tuo browser le partite recenti e la lingua serve a farti continuare più tardi. Succede solo con il tuo consenso (art. 6.1.a), che puoi ritirare quando vuoi.",
    "L’indirizzo IP è trattato per mantenere il sito sicuro e funzionante (art. 6.1.f)."] },
  { title: "Per quanto tempo", text: [
    "La partita viene cancellata {hours} ore dopo l’inizio, con i nomi e le mosse.",
    "Nel browser, i dati di una partita scaduta vengono cancellati alla tua prossima visita. La lingua e la tua risposta su questa scelta restano al massimo sei mesi.",
    "Senza il tuo consenso, i dati della partita restano solo nella scheda aperta. L’unica cosa che rimane è la tua risposta, per non ripetere la domanda a ogni visita."] },
  { title: "Chi può vederli", text: ["Gli altri giocatori della partita, e chi ne ha il codice, vedono il nome che hai scritto."] },
  { title: "Chi tratta i dati per noi", needs: "processors", text: [
    "{processors}. Alcuni di questi fornitori possono trattare i dati fuori dall’Unione Europea."] },
  { title: "Video di YouTube", text: [
    "Il video delle regole viene caricato solo quando lo avvii. In quel momento YouTube (Google) riceve il tuo indirizzo IP e può conservare dati nel tuo browser, secondo la propria informativa sulla privacy. Se non lo avvii, a YouTube non viene inviato nulla."] },
  { title: "I tuoi diritti", text: [
    "Puoi chiedere l’accesso, la rettifica, la cancellazione, la limitazione o una copia dei tuoi dati, e opporti al loro uso, tramite il contatto qui sopra. Puoi anche presentare reclamo all’autorità di protezione dei dati (in Italia, il Garante per la protezione dei dati personali)."] },
];
