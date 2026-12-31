import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from './api';
import { Acces, Candidature, EtatCandidature, Offre, ResultatSource } from './modeles';
import { MonProfil } from './mon-profil';
import { Preparation } from './preparation';

type Onglet = 'offres' | 'candidatures' | 'sites' | 'profil';

/** Écran unique : offres, candidatures et autres sites. */
@Component({
  selector: 'app-root',
  imports: [FormsModule, DatePipe, Preparation, MonProfil],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  private readonly api = inject(Api);

  readonly onglet = signal<Onglet>('offres');
  readonly offres = signal<Offre[]>([]);
  readonly choisieId = signal<number | null>(null);
  readonly detailMobile = signal(false);
  readonly refusees = signal(false);
  readonly recherche = signal('');
  /** « UTILES » cache les offres limitées à d'autres pays. */
  readonly acces = signal<Acces | '' | 'UTILES'>('UTILES');
  readonly noteMin = signal(0);
  readonly lecture = signal(false);
  readonly resultats = signal<ResultatSource[]>([]);
  readonly message = signal('');
  readonly erreur = signal('');

  readonly candidatures = signal<Candidature[]>([]);
  readonly filtreEtat = signal<EtatCandidature | ''>('');
  readonly formulaire = signal(false);
  saisie = this.saisieVide();
  /** Offre dont la candidature est en préparation. */
  readonly preparationId = signal<number | null>(null);
  /** Offre d'un autre site, saisie à la main. */
  autre = this.autreVide();
  readonly autrePrete = signal(false);

  readonly etats: { code: EtatCandidature; nom: string }[] = [
    { code: 'ENVOYEE', nom: 'Envoyée' },
    { code: 'VUE', nom: 'Vue' },
    { code: 'ENTRETIEN', nom: 'Entretien' },
    { code: 'ACCEPTEE', nom: 'Acceptée' },
    { code: 'REFUSEE', nom: 'Refusée' },
  ];

  readonly sites = [
    { nom: 'Emploitic', zone: 'Algérie', texte: 'Offres Java', url: 'https://emploitic.com/offres-d-emploi?search=java' },
    { nom: 'Emploitic', zone: 'Algérie', texte: 'Offres développeur', url: 'https://emploitic.com/offres-d-emploi?search=d%C3%A9veloppeur' },
    { nom: 'Emploi Partner', zone: 'Algérie', texte: 'Page d’accueil', url: 'https://www.emploipartner.com/fr' },
    { nom: 'Bayt', zone: 'Algérie', texte: 'Offres Java en Algérie', url: 'https://www.bayt.com/en/algeria/jobs/java-jobs/' },
    { nom: 'Bayt', zone: 'Golfe', texte: 'Offres Java : Émirats arabes unis', url: 'https://www.bayt.com/en/uae/jobs/java-jobs/' },
    { nom: 'Bayt', zone: 'Golfe', texte: 'Offres Java : Arabie saoudite', url: 'https://www.bayt.com/en/saudi-arabia/jobs/java-jobs/' },
    { nom: 'Bayt', zone: 'Golfe', texte: 'Offres Java : Qatar', url: 'https://www.bayt.com/en/qatar/jobs/java-jobs/' },
    { nom: 'Bayt', zone: 'Golfe', texte: 'Offres Java : Bahreïn', url: 'https://www.bayt.com/en/bahrain/jobs/java-jobs/' },
    { nom: 'Bayt', zone: 'Golfe', texte: 'Offres Java : Koweït', url: 'https://www.bayt.com/en/kuwait/jobs/java-jobs/' },
    { nom: 'Bayt', zone: 'Golfe', texte: 'Offres Java : Oman', url: 'https://www.bayt.com/en/oman/jobs/java-jobs/' },
    { nom: 'Naukrigulf', zone: 'Golfe', texte: 'Développeur Java, tout le Golfe et le Maghreb', url: 'https://www.naukrigulf.com/java-developer-jobs' },
    { nom: 'GulfTalent', zone: 'Golfe', texte: 'Développeur Java, tout le Moyen-Orient', url: 'https://www.gulftalent.com/jobs/title/java-developer' },
    { nom: 'Apec', zone: 'France', texte: 'Java Angular, les plus récentes', url: 'https://www.apec.fr/candidat/recherche-emploi.html/emploi?q=java%20angular&sortsType=DATE' },
    { nom: 'Apec', zone: 'France', texte: 'Java Spring, les plus récentes', url: 'https://www.apec.fr/candidat/recherche-emploi.html/emploi?q=java%20spring&sortsType=DATE' },
    { nom: 'LinkedIn', zone: 'Tous pays', texte: 'Offres Java Spring', url: 'https://www.linkedin.com/jobs/search/?keywords=java%20spring' },
  ];

  /** Zones affichées dans l'onglet des autres sites. */
  readonly zones = [...new Set(this.sites.map((s) => s.zone))];

  readonly visibles = computed(() => {
    const mots = this.simple(this.recherche()).split(' ').filter(Boolean);
    return this.offres().filter((o) => {
      const t = this.simple(`${o.titre} ${o.entreprise ?? ''} ${o.lieu ?? ''} ${o.pointsForts}`);
      return o.score >= this.noteMin() && this.accesChoisi(o.acces) && mots.every((m) => t.includes(m));
    });
  });

  readonly cachees = computed(() => this.acces() === 'UTILES' ? this.offres().filter((o) => o.acces === 'LIMITE').length : 0);
  readonly choisie = computed(() => this.visibles().find((o) => o.id === this.choisieId()) ?? null);
  readonly nouvelles = computed(() => this.refusees() ? 0 : this.offres().filter((o) => o.statut === 'NOUVELLE' && this.accesChoisi(o.acces)).length);
  readonly suivies = computed(() => this.candidatures().filter((c) => !this.filtreEtat() || c.etat === this.filtreEtat()));

  constructor() {
    this.chargerOffres();
    this.chargerCandidatures();
    this.actualiser();
  }

  /** Lit les sites puis recharge la liste. */
  actualiser(): void {
    if (this.lecture()) return;
    this.lecture.set(true);
    this.erreur.set('');
    this.api.actualiser().subscribe({
      next: (r) => {
        this.resultats.set(r);
        this.lecture.set(false);
        this.chargerOffres();
      },
      error: () => {
        this.lecture.set(false);
        this.panne();
      },
    });
  }

  /** Charge la liste des offres. */
  chargerOffres(): void {
    this.api.offres(this.refusees()).subscribe({ next: (o) => this.offres.set(o), error: () => this.panne() });
  }

  /** Passe des offres à traiter aux offres écartées. */
  voirRefusees(oui: boolean): void {
    this.refusees.set(oui);
    this.choisieId.set(null);
    this.detailMobile.set(false);
    this.chargerOffres();
  }

  /** Ouvre le détail d'une offre et la marque comme vue. */
  choisir(o: Offre): void {
    this.choisieId.set(o.id);
    this.detailMobile.set(true);
    this.message.set('');
    if (o.statut === 'NOUVELLE') {
      this.api.statut(o.id, 'VUE').subscribe({ next: (n) => this.remplacer(n), error: () => this.panne() });
    }
  }

  /** Écarte une offre. */
  ecarter(o: Offre): void {
    this.api.statut(o.id, 'REFUSEE').subscribe({ next: () => this.retirer(o, 'Offre écartée.'), error: () => this.panne() });
  }

  /** Remet une offre écartée dans la liste. */
  remettre(o: Offre): void {
    this.api.statut(o.id, 'VUE').subscribe({ next: () => this.retirer(o, 'Offre remise dans la liste.'), error: () => this.panne() });
  }

  /** Note que l'utilisateur a postulé lui-même. */
  postuler(o: Offre): void {
    this.api.postuler(o.id).subscribe({
      next: () => {
        this.retirer(o, 'Candidature ajoutée au suivi.');
        this.chargerCandidatures();
      },
      error: () => this.panne(),
    });
  }

  /** Charge les candidatures. */
  chargerCandidatures(): void {
    this.api.candidatures().subscribe({ next: (c) => this.candidatures.set(c), error: () => this.panne() });
  }

  /** Enregistre un changement sur une candidature. */
  modifier(c: Candidature, m: { etat?: EtatCandidature; note?: string }): void {
    this.api.modifier(c.id, m).subscribe({
      next: (n) => {
        this.erreur.set('');
        this.candidatures.update((l) => l.map((x) => (x.id === n.id ? n : x)));
      },
      error: () => this.panne(),
    });
  }

  /** Ajoute la candidature saisie. */
  ajouter(): void {
    this.api.ajouter(this.saisie).subscribe({
      next: () => {
        this.erreur.set('');
        this.saisie = this.saisieVide();
        this.formulaire.set(false);
        this.chargerCandidatures();
      },
      error: (e) => e.status === 400
        ? this.erreur.set('Vérifie l’entreprise, le poste et le lien (il doit commencer par https://).')
        : this.panne(),
    });
  }

  /** Change d'onglet. */
  aller(o: Onglet): void {
    this.onglet.set(o);
    this.message.set('');
  }

  /** Accepte un lien vide ou une adresse web. */
  lienCorrect(url: string): boolean {
    return !url.trim() || /^https?:\/\/\S+$/i.test(url.trim());
  }

  /** Compte les candidatures d'un état. */
  nombre(etat: EtatCandidature): number {
    return this.candidatures().filter((c) => c.etat === etat).length;
  }

  /** Découpe une liste enregistrée avec des points-virgules. */
  liste(t: string | null): string[] {
    return t ? t.split(';') : [];
  }

  /** Indique si une offre passe le filtre d'accès. */
  accesChoisi(a: Acces): boolean {
    const filtre = this.acces();
    return !filtre || (filtre === 'UTILES' ? a !== 'LIMITE' : a === filtre);
  }

  /** Traduit l'accès au poste. */
  nomAcces(a: Acces): string {
    return { OUVERT: 'Accessible depuis l’Algérie', AUTORISATION: 'Sur place, visa nécessaire', LIMITE: 'Limité à certains pays' }[a];
  }

  /** Donne l'appréciation d'une note. */
  niveau(score: number): 'haut' | 'moyen' | 'bas' {
    return score >= 70 ? 'haut' : score >= 50 ? 'moyen' : 'bas';
  }

  private remplacer(o: Offre): void {
    this.offres.update((l) => l.map((x) => (x.id === o.id ? o : x)));
  }

  private retirer(o: Offre, message: string): void {
    this.offres.update((l) => l.filter((x) => x.id !== o.id));
    this.choisieId.set(null);
    this.detailMobile.set(false);
    this.erreur.set('');
    this.message.set(message);
  }

  private panne(): void {
    this.erreur.set('Le programme ne répond pas. Vérifie que sa fenêtre est toujours ouverte, puis recharge la page.');
  }

  private simple(t: string): string {
    return t.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase();
  }

  /** Passe de l'offre préparée au suivi, sans tout retaper. */
  suivreAutre(): void {
    this.saisie = { ...this.saisieVide(), entreprise: this.autre.entreprise, poste: this.autre.poste, ville: this.autre.lieu, url: this.autre.url };
    this.autre = this.autreVide();
    this.autrePrete.set(false);
    this.formulaire.set(true);
    this.aller('candidatures');
  }

  private autreVide() {
    return { poste: '', entreprise: '', lieu: '', url: '', texte: '' };
  }

  private saisieVide() {
    const j = new Date();
    const deux = (n: number) => String(n).padStart(2, '0');
    return {
      entreprise: '', poste: '', ville: '', site: '', url: '',
      dateEnvoi: `${j.getFullYear()}-${deux(j.getMonth() + 1)}-${deux(j.getDate())}`,
    };
  }
}
