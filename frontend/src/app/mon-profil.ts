import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from './api';
import { MonProfil as Profil } from './modeles';

/** Coordonnées utilisées pour remplir les formulaires. */
@Component({
  selector: 'app-mon-profil',
  imports: [FormsModule],
  template: `
    <p class="intro">L’extension Chrome utilise ces informations pour remplir les formulaires. Elles restent sur ton ordinateur.</p>
    @if (profil(); as p) {
      <form (ngSubmit)="enregistrer(p)">
        @for (c of champs; track c.cle) {
          <label>{{ c.nom }}
            <input [type]="c.type ?? 'text'" [name]="c.cle" maxlength="300" [placeholder]="c.exemple ?? ''" [(ngModel)]="p[c.cle]">
          </label>
        }
        <p class="note">Le préavis et les salaires ne sont jamais écrits automatiquement : l’extension te les rappelle et tu choisis quoi répondre.</p>
        <button type="submit">Enregistrer</button>
        @if (message()) { <p class="message" role="status">{{ message() }}</p> }
      </form>
    }
  `,
  styles: `
    .intro, .note { max-width: 65ch; margin: 0 0 16px; }
    form { display: grid; grid-template-columns: repeat(auto-fit, minmax(260px, 1fr)); gap: 14px; background: #fff; border: 1px solid var(--trait); border-radius: 8px; padding: 20px; }
    label { display: grid; gap: 4px; font-size: 14px; }
    input { padding: 8px 10px; border: 1px solid #8fa3b7; border-radius: 6px; min-width: 0; font: inherit; font-size: 16px; }
    .note, .message { grid-column: 1 / -1; margin: 0; }
    .note { color: var(--discret); font-size: 14px; }
    button { justify-self: start; font: inherit; background: var(--bleu); color: #fff; border: 0; border-radius: 6px; padding: 10px 18px; cursor: pointer; }
  `,
})
export class MonProfil {
  private readonly api = inject(Api);
  readonly profil = signal<Profil | null>(null);
  readonly message = signal('');

  readonly champs: { cle: keyof Profil; nom: string; type?: string; exemple?: string }[] = [
    { cle: 'prenom', nom: 'Prénom' },
    { cle: 'nom', nom: 'Nom' },
    { cle: 'email', nom: 'Email', type: 'email' },
    { cle: 'telephone', nom: 'Téléphone', type: 'tel', exemple: '+213…' },
    { cle: 'ville', nom: 'Ville' },
    { cle: 'pays', nom: 'Pays' },
    { cle: 'nationalite', nom: 'Pays de nationalité' },
    { cle: 'posteActuel', nom: 'Poste actuel' },
    { cle: 'entreprise', nom: 'Entreprise actuelle' },
    { cle: 'linkedin', nom: 'LinkedIn', type: 'url' },
    { cle: 'github', nom: 'GitHub', type: 'url' },
    { cle: 'portfolio', nom: 'Portfolio', type: 'url' },
    { cle: 'preavis', nom: 'Préavis', exemple: 'Nombre de mois' },
    { cle: 'salaireAlgerie', nom: 'Salaire souhaité en Algérie', exemple: 'Montant et devise' },
    { cle: 'salaireEtranger', nom: 'Salaire souhaité à l’étranger', exemple: 'Montant et devise' },
  ];

  constructor() {
    this.api.profil().subscribe({
      next: (p) => this.profil.set(p),
      error: () => this.message.set('Le programme ne répond pas.'),
    });
  }

  /** Enregistre les coordonnées. */
  enregistrer(p: Profil): void {
    this.api.enregistrerProfil(p).subscribe({
      next: () => this.message.set('Profil enregistré.'),
      error: (e) => this.message.set(e.status === 400 ? 'Les liens doivent commencer par https://' : 'Le programme ne répond pas.'),
    });
  }
}
