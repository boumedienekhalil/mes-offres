/**
 * Remplit les champs reconnus de la page. N'écrase rien, ne coche rien et n'envoie jamais le formulaire.
 * Cette fonction est copiée dans la page : elle ne doit utiliser que ses paramètres.
 *
 * @param {object} d candidature préparée par le programme
 * @param {string|null} cvBase64 CV en PDF, ou null
 * @returns {{remplis: string[], reste: string[]}} champs remplis et champs à compléter
 */
function remplirFormulaire(d, cvBase64) {
  const p = d.profil;
  const remplis = [];
  const reste = [];
  const simple = (t) => (t || '').normalize('NFD').replace(/\p{M}/gu, '').replace(/([a-z])([A-Z])/g, '$1 $2')
    .toLowerCase().replace(/[_\-\[\].*:]+/g, ' ').replace(/\s+/g, ' ').trim();

  // L'ordre compte : le premier motif qui correspond gagne. Sans valeur, le champ reste à l'utilisateur.
  const regles = [
    [/captcha|mot de passe|password|code (de )?(verification|sms)|iban|card number|numero de carte/, null],
    [/salai?r|salary|remuneration|pretention|compensation|ctc/, null],
    [/preavis|notice|disponib|availab|start date|date de debut|joining/, null],
    [/experience|years|annees|telco|visa|sponsor|permis|authori[sz]|autoris|relocat/, null],
    [/genre|gender|sexe|birth|naissance|marital|handicap|disab|ethnic|race\b|religion/, null],
    [/referr|recommand|parrain|how did you hear|comment avez vous|manager|supervis|emergency|urgence/, null],
    [/linkedin/, p.linkedin],
    [/github|gitlab/, p.github],
    [/portfolio|site web|website|personal site|site personnel/, p.portfolio],
    [/e ?mail|courriel/, p.email],
    [/country code|indicatif|dial code/, null],
    [/phone|telephone|mobile|portable|\btel\b/, p.telephone],
    [/first name|given name|prenom|\bfname\b/, p.prenom],
    [/last name|family name|surname|nom de famille|\blname\b/, p.nom],
    [/lettre|cover letter|motivation|message (au|to)|votre message|your message/, d.lettre],
    [/nationalit/, p.nationalite, 'liste'],
    [/(current|actuel).*(company|employer|entreprise|employeur|societe)|employeur actuel/, p.entreprise],
    [/(current|actuel).*(position|title|job|role|poste|fonction)|poste actuel|job title/, p.posteActuel],
    [/company|entreprise|employer|societe/, null],
    [/\b(country|pays)\b/, p.pays, 'liste'],
    [/current location|localisation|lieu de residence|where are you (based|located)/, [p.ville, p.pays].filter(Boolean).join(', ')],
    [/\b(city|ville)\b/, p.ville],
    [/user ?name|identifiant|login|file ?name|nom d ?utilisateur/, null],
    [/full name|nom complet|nom et prenom|prenom et nom|your name|votre nom|^name\b/, [p.prenom, p.nom].filter(Boolean).join(' ')],
    [/^nom\b/, p.nom],
  ];

  const visible = (e) => {
    const s = getComputedStyle(e);
    const r = e.getBoundingClientRect();
    return s.visibility !== 'hidden' && s.display !== 'none' && r.width > 0 && r.height > 0;
  };
  // Texte du libellé, sans les options d'une liste placée dedans
  const texteSeul = (l) => {
    const copie = l.cloneNode(true);
    copie.querySelectorAll('select,textarea,button,script,style').forEach((x) => x.remove());
    return copie.textContent;
  };
  const libelle = (e) => {
    const refs = (e.getAttribute('aria-labelledby') || '').split(/\s+/).filter(Boolean)
      .map((i) => e.ownerDocument.getElementById(i)?.innerText).filter(Boolean).join(' ');
    let t = [...(e.labels || [])].map(texteSeul).join(' ').trim() || refs || e.getAttribute('aria-label') || '';
    if (!t.trim()) {
      // Libellé écrit juste avant le champ, sans lien technique
      let bloc = e;
      for (let i = 0; i < 3 && bloc && !t.trim(); i++) {
        const avant = bloc.previousElementSibling;
        if (avant && !avant.querySelector('input,select,textarea') && (avant.innerText || '').trim().length < 100) {
          t = avant.innerText || '';
        }
        bloc = bloc.parentElement;
        if (bloc && bloc.querySelectorAll('input:not([type=hidden]),select,textarea').length > 1) break;
      }
    }
    return (t.trim() || e.placeholder || e.name || e.id || '').trim().replace(/\s+/g, ' ').slice(0, 90);
  };
  const ecrire = (e, valeur) => {
    const proto = e.tagName === 'TEXTAREA' ? HTMLTextAreaElement : e.tagName === 'SELECT' ? HTMLSelectElement : HTMLInputElement;
    Object.getOwnPropertyDescriptor(proto.prototype, 'value').set.call(e, valeur);
    e.dispatchEvent(new Event('input', { bubbles: true }));
    e.dispatchEvent(new Event('change', { bubbles: true }));
  };
  const marquer = (e, couleur) => { e.style.outline = `3px solid ${couleur}`; e.style.outlineOffset = '2px'; };
  const VERT = '#18744a';
  const ROUGE = '#c0392b';
  const PAYS = { algeria: /algeri|algerie/, algerie: /algeri|algerie/ };

  const champs = [...document.querySelectorAll('input,textarea,select')];
  const groupesVus = new Set();
  for (const e of champs) {
    const type = (e.type || '').toLowerCase();
    if (e.disabled || e.readOnly || ['hidden', 'password', 'submit', 'button', 'search', 'image', 'reset'].includes(type)) continue;
    const titre = libelle(e);
    // Moins fiables que le libellé affiché : utilisés seulement si celui-ci ne dit rien
    const technique = `${e.name || ''} ${e.id || ''} ${e.getAttribute('autocomplete') || ''}`;

    if (type === 'file') {
      const t = simple(`${titre} ${technique}`);
      const accepte = !e.accept || /pdf|\*/i.test(e.accept);
      if (cvBase64 && !e.files.length && accepte && /\bcv\b|resume|curriculum/.test(t) && !/lettre|cover|photo/.test(simple(titre))) {
        const octets = Uint8Array.from(atob(cvBase64), (c) => c.charCodeAt(0));
        const nom = `CV_${p.prenom}_${p.nom}.pdf`.replace(/\s+/g, '_');
        const dt = new DataTransfer();
        dt.items.add(new File([octets], nom, { type: 'application/pdf' }));
        e.files = dt.files;
        e.dispatchEvent(new Event('input', { bubbles: true }));
        e.dispatchEvent(new Event('change', { bubbles: true }));
        remplis.push('CV');
        marquer(visible(e) ? e : e.parentElement, VERT);
      } else if (!e.files.length) {
        reste.push(titre || 'Fichier à joindre');
        marquer(visible(e) ? e : e.parentElement, ROUGE);
      }
      continue;
    }
    if (!visible(e)) continue;
    if (type === 'checkbox' || type === 'radio') {
      const groupe = e.name || e.id;
      const coche = e.checked || (type === 'radio' && champs.some((x) => x.name === e.name && x.checked));
      if (!coche && !groupesVus.has(groupe)) {
        groupesVus.add(groupe);
        reste.push(type === 'radio' ? `Choix : ${titre}` : `Case : ${titre}`);
        marquer(e, ROUGE);
      }
      continue;
    }
    if (e.tagName === 'SELECT' ? e.selectedIndex > 0 && e.value : e.value.trim()) continue;

    const regle = regles.find(([m]) => m.test(simple(titre))) || regles.find(([m]) => m.test(simple(technique)));
    let valeur = regle?.[1];
    if (valeur && e.tagName === 'SELECT') {
      const cible = simple(valeur);
      const motif = PAYS[cible];
      const option = regle[2] === 'liste'
        ? [...e.options].find((o) => motif ? motif.test(simple(o.text)) : simple(o.text) === cible)
        : null;
      valeur = option && !e.multiple ? option.value : null;
    } else if (valeur && e.tagName === 'INPUT') {
      const court = regle[1] === d.lettre;
      const mauvaisType = (type === 'email' && valeur !== p.email) || (type === 'url' && !/^https?:/.test(valeur))
        || !['text', 'email', 'tel', 'url', ''].includes(type);
      if (court || mauvaisType) valeur = null;
    }
    if (valeur && e.maxLength > 0 && valeur.length > e.maxLength) valeur = null;

    if (valeur) {
      ecrire(e, valeur);
      remplis.push(titre);
      marquer(e, VERT);
    } else {
      reste.push(titre || 'Champ sans nom');
      marquer(e, ROUGE);
    }
  }
  return { remplis, reste };
}
