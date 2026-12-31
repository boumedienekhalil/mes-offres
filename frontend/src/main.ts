import { bootstrapApplication } from '@angular/platform-browser';
import { provideHttpClient } from '@angular/common/http';
import { registerLocaleData } from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { LOCALE_ID } from '@angular/core';
import { App } from './app/app';

registerLocaleData(localeFr);

bootstrapApplication(App, {
  providers: [provideHttpClient(), { provide: LOCALE_ID, useValue: 'fr-FR' }],
}).catch((e) => console.error(e));
