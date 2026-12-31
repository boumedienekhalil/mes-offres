const SERVEUR = 'http://127.0.0.1:8099/api';
const $ = (id) => document.getElementById(id);
let candidature = null;

/** Lit la candidature préparée dans le programme. */
async function charger() {
  try {
    const r = await fetch(`${SERVEUR}/preparation`, { cache: 'no-store' });
    if (r.status === 404) {
      $('poste').textContent = 'Aucune candidature préparée';
      $('message').textContent = 'Dans « Mes offres », ouvre une offre et clique sur « Préparer ma candidature ».';
      return;
    }
    if (!r.ok) throw new Error(String(r.status));
    candidature = await r.json();
    $('poste').textContent = candidature.poste;
    $('entreprise').textContent = candidature.entreprise || '';
    $('actions').hidden = false;
    const { preavis, salaireAlgerie, salaireEtranger } = candidature.profil;
    for (const [nom, valeur] of [['Préavis', preavis], ['Salaire en Algérie', salaireAlgerie], ['Salaire à l’étranger', salaireEtranger]]) {
      if (!valeur) continue;
      $('rappel').hidden = false;
      $('rappel').append(Object.assign(document.createElement('dt'), { textContent: nom }),
        Object.assign(document.createElement('dd'), { textContent: valeur }));
    }
  } catch {
    $('poste').textContent = 'Le programme est fermé';
    $('message').textContent = 'Lance « Mes Offres » sur ton Mac, puis rouvre cette fenêtre.';
  }
}

/** Lit le CV dans la langue de l'offre. */
async function lireCv() {
  if (!candidature.cv) return null;
  const r = await fetch(`${SERVEUR}/cv/${candidature.langue}`, { cache: 'no-store' });
  if (!r.ok) return null;
  const octets = new Uint8Array(await r.arrayBuffer());
  let texte = '';
  for (let i = 0; i < octets.length; i += 8192) texte += String.fromCharCode(...octets.subarray(i, i + 8192));
  return btoa(texte);
}

$('remplir').addEventListener('click', async () => {
  $('message').textContent = 'Remplissage…';
  try {
    const [onglet] = await chrome.tabs.query({ active: true, currentWindow: true });
    const resultats = await chrome.scripting.executeScript({
      target: { tabId: onglet.id, allFrames: true },
      func: remplirFormulaire,
      args: [candidature, await lireCv()],
    });
    const remplis = resultats.flatMap((r) => r.result?.remplis ?? []);
    const reste = resultats.flatMap((r) => r.result?.reste ?? []);
    if (!remplis.length && !reste.length) {
      $('message').textContent = 'Pas de formulaire ici. Ouvre d’abord la page où tu écris ton nom et ton email.';
      return;
    }
    $('message').textContent = `${remplis.length} champ${remplis.length > 1 ? 's remplis' : ' rempli'}. Relis tout, puis envoie toi-même.`;
    $('reste').hidden = !reste.length;
    $('liste').replaceChildren(...reste.map((t) => Object.assign(document.createElement('li'), { textContent: t })));
  } catch {
    $('message').textContent = 'Chrome ne permet pas de remplir cette page.';
  }
});

$('copier').addEventListener('click', async () => {
  await navigator.clipboard.writeText(candidature.lettre || '');
  $('message').textContent = 'Lettre copiée.';
});

charger();
