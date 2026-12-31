import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import {
  Candidature, CandidaturePreparee, DemandeLettre, EtatCandidature, Lettre, MonProfil, Offre, ResultatSource, StatutOffre,
} from './modeles';

/** Appels au serveur local. */
@Injectable({ providedIn: 'root' })
export class Api {
  private readonly http = inject(HttpClient);

  /** Liste les offres à traiter, ou celles écartées. */
  offres(refusees: boolean) {
    return this.http.get<Offre[]>('/api/offres', { params: { refusees } });
  }

  /** Lit les sites et ajoute les nouvelles offres. */
  actualiser() {
    return this.http.post<ResultatSource[]>('/api/offres/actualiser', null);
  }

  /** Change la situation d'une offre. */
  statut(id: number, statut: StatutOffre) {
    return this.http.put<Offre>(`/api/offres/${id}/statut/${statut}`, null);
  }

  /** Enregistre une candidature envoyée. */
  postuler(id: number) {
    return this.http.post<Candidature>(`/api/offres/${id}/candidature`, null);
  }

  /** Liste les candidatures. */
  candidatures() {
    return this.http.get<Candidature[]>('/api/candidatures');
  }

  /** Ajoute une candidature faite sur un autre site. */
  ajouter(c: Partial<Candidature>) {
    return this.http.post<Candidature>('/api/candidatures', c);
  }

  /** Change l'avancement ou la remarque d'une candidature. */
  modifier(id: number, m: { etat?: EtatCandidature; note?: string }) {
    return this.http.put<Candidature>(`/api/candidatures/${id}`, m);
  }

  /** Lit les coordonnées. */
  profil() {
    return this.http.get<MonProfil>('/api/mon-profil');
  }

  /** Enregistre les coordonnées. */
  enregistrerProfil(p: MonProfil) {
    return this.http.put<MonProfil>('/api/mon-profil', p);
  }

  /** Demande une proposition de lettre. */
  lettre(d: DemandeLettre) {
    return this.http.post<Lettre>('/api/lettre', d);
  }

  /** Transmet la candidature relue à l'extension. */
  preparer(c: CandidaturePreparee) {
    return this.http.put<void>('/api/preparation', c);
  }
}
