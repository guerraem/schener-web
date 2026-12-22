// Privacy notice. {controller}, {contact}, {processors} and {hours} come from the server.
export default [
  { title: "Who is responsible", text: ["{controller}. Contact: {contact}"] },
  { title: "What data we use", text: [
    "The name or nickname you write, the character you choose and your moves. You do not need to use your real name.",
    "A secret code, created at random, that links your browser to your seat in the match.",
    "We do not ask for an email address or registration, and we use no advertising, visit statistics or tracking. As with any website, the server receives your IP address in order to answer."] },
  { title: "What it is for", text: [
    "The name, the moves and the code make the match work, which is the service you ask for (Art. 6(1)(b) GDPR).",
    "Keeping your recent matches and language in your browser lets you continue later. It happens only with your consent (Art. 6(1)(a)), which you can withdraw at any time.",
    "The IP address is processed to keep the site safe and working (Art. 6(1)(f))."] },
  { title: "For how long", text: [
    "The match is deleted {hours} hours after it starts, with the names and the moves.",
    "In your browser, the data of an expired match is deleted on your next visit. The language and your answer to this question are kept for up to six months.",
    "Without your consent, the data of the match stays only in the open tab. The only thing that remains is your answer, so that we do not ask again at every visit."] },
  { title: "Who can see it", text: ["The other players of the match, and anyone who has its code, see the name you wrote."] },
  { title: "Who processes data for us", needs: "processors", text: [
    "{processors}. Some of these providers may process the data outside the European Union."] },
  { title: "YouTube video", text: [
    "The video of the rules is loaded only when you start it. At that moment YouTube (Google) receives your IP address and may keep data in your browser, under its own privacy policy. If you do not start it, nothing is sent to YouTube."] },
  { title: "Your rights", text: [
    "You can ask for access, correction, deletion, restriction or a copy of your data, and object to its use, through the contact above. You can also complain to the data protection authority of your country."] },
];
