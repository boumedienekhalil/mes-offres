import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from './api';
import { Langue } from './modeles';

/** Prépare une candidature : lettre à relire, puis ouverture de l'annonce. N'envoie rien. */
@Component({
  selector: 'app-preparation',
  imports: [FormsModule],
  template: `
    <div class="entete">
      <h3>Ta lettre</h3>
      <div class="langues" role="group" aria-label="Langue de la lettre">
        <button type="button" [class.actif]="langue() === 'fr'" (click)="rediger('fr')">Français</button>
        <button type="button" [class.actif]="langue() === 'en'" (click)="rediger('en')">Anglais</button>
      </div>
    </div>
    @if (modifiee()) { <p class="aide">Changer de langue remplace tes modifications.</p> }
    <textarea rows="14" aria-label="Lettre" [ngModel]="lettre()" (ngModelChange)="ecrire($event)"></textarea>
    <p class="aide">Relis la lettre. L’extension Chrome la reprend avec ton profil et ton CV en {{ langue() === 'en' ? 'anglais' : 'français' }}.</p>
    @if (erreur()) { <p class="erreur" role="alert">{{ erreur() }}</p> }
    @if (prete()) { <p class="prete" role="status">Prête. Sur la page du formulaire, clique sur l’extension « Mes offres » puis « Remplir le formulaire ».</p> }
    <div class="boutons">
      @if (url()) {
        <a class="principal" [href]="url()" target="_blank" rel="noopener" (click)="valider()">Ouvrir l’annonce et préparer</a>
      } @else {
        <button type="button" class="principal" (click)="valider()">Préparer</button>
      }
      <button type="button" (click)="copier()">{{ copiee() ? 'Copiée' : 'Copier la lettre' }}</button>
      <button type="button" (click)="ferme.emit()">Fermer</button>
    </div>
  `,
  styleUrl: './preparation.css',
})
export class Preparation implements OnInit {
  private readonly api = inject(Api);

  readonly poste = input.required<string>();
  readonly entreprise = input('');
  readonly lieu = input('');
  readonly texte = input('');
  readonly url = input('');
  readonly ferme = output<void>();

  readonly langue = signal<Langue>('fr');
  readonly lettre = signal('');
  readonly modifiee = signal(false);
  readonly copiee = signal(false);
  readonly prete = signal(false);
  readonly erreur = signal('');

  ngOnInit(): void {
    this.rediger(null);
  }

  /** Demande une proposition de lettre, dans la langue de l'annonce si aucune n'est choisie. */
  rediger(langue: Langue | null): void {
    this.api.lettre({ poste: this.poste(), entreprise: this.entreprise(), lieu: this.lieu(), texte: this.texte(), langue }).subscribe({
      next: (l) => {
        this.langue.set(l.langue);
        this.lettre.set(l.texte);
        this.modifiee.set(false);
        this.prete.set(false);
        this.erreur.set('');
      },
      error: () => this.panne(),
    });
  }

  /** Garde le texte modifié. */
  ecrire(texte: string): void {
    this.lettre.set(texte);
    this.modifiee.set(true);
    this.prete.set(false);
  }

  /** Transmet la candidature relue à l'extension. */
  valider(): void {
    this.api.preparer({
      poste: this.poste(), entreprise: this.entreprise(), url: this.url(), langue: this.langue(), lettre: this.lettre(),
    }).subscribe({
      next: () => {
        this.prete.set(true);
        this.erreur.set('');
      },
      error: () => this.panne(),
    });
  }

  /** Copie la lettre. */
  async copier(): Promise<void> {
    await navigator.clipboard.writeText(this.lettre());
    this.copiee.set(true);
    setTimeout(() => this.copiee.set(false), 2000);
  }

  private panne(): void {
    this.erreur.set('Le programme ne répond pas. Vérifie que sa fenêtre est toujours ouverte.');
  }
}
