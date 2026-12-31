export type StatutOffre = 'NOUVELLE' | 'VUE' | 'REFUSEE' | 'POSTULEE';
export type EtatCandidature = 'ENVOYEE' | 'VUE' | 'ENTRETIEN' | 'ACCEPTEE' | 'REFUSEE';
export type Acces = 'OUVERT' | 'AUTORISATION' | 'LIMITE';

/** Offre d'emploi notée par le serveur. */
export interface Offre {
  id: number;
  source: string;
  titre: string;
  entreprise: string | null;
  lieu: string | null;
  teletravail: boolean;
  acces: Acces;
  url: string;
  salaire: string | null;
  description: string;
  datePublication: string | null;
  score: number;
  pointsForts: string;
  averifier: string;
  statut: StatutOffre;
}

/** Candidature envoyée. */
export interface Candidature {
  id: number;
  entreprise: string;
  poste: string;
  ville: string | null;
  site: string | null;
  url: string | null;
  dateEnvoi: string;
  etat: EtatCandidature;
  note: string | null;
}

/** Résultat de la lecture d'un site. */
export interface ResultatSource {
  source: string;
  etat: 'LUE' | 'ATTENTE' | 'ERREUR';
  ajoutees: number;
  prochaineLecture: string;
}

export type Langue = 'fr' | 'en';

/** Coordonnées utilisées pour remplir les formulaires. */
export interface MonProfil {
  prenom: string;
  nom: string;
  email: string;
  telephone: string;
  ville: string;
  pays: string;
  nationalite: string;
  posteActuel: string;
  entreprise: string;
  linkedin: string;
  github: string;
  portfolio: string;
  preavis: string;
  salaireAlgerie: string;
  salaireEtranger: string;
}

/** Offre pour laquelle une lettre est demandée. */
export interface DemandeLettre {
  poste: string;
  entreprise: string;
  lieu: string;
  texte: string;
  langue: Langue | null;
}

/** Lettre proposée par le serveur. */
export interface Lettre {
  langue: Langue;
  texte: string;
  competences: string[];
}

/** Candidature transmise à l'extension. */
export interface CandidaturePreparee {
  poste: string;
  entreprise: string;
  url: string;
  langue: Langue;
  lettre: string;
}
