
import { Component, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ReactiveFormsModule, FormControl, FormGroup, Validators } from '@angular/forms';

@Component({
  selector: 'app-root',
  imports: [ReactiveFormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {

  private http = inject(HttpClient);

  services = [
    {
      number: '01',
      title: 'APPROVISIONNEMENT',
      description: 'Une présence au cœur du marché.'
    },
    {
      number: '02',
      title: 'SÉLECTION',
      description: 'La connaissance des produits de la mer.'
    },
    {
      number: '03',
      title: 'PRÉPARATION',
      description: 'Des solutions adaptées aux professionnels.'
    },
    {
      number: '04',
      title: 'DISTRIBUTION',
      description: 'Du marché jusqu’à nos partenaires.'
    }
  ];

  contactForm = new FormGroup({
    name: new FormControl('', [
      Validators.required,
      Validators.maxLength(100)
    ]),
    email: new FormControl('', [
      Validators.required,
      Validators.email,
      Validators.maxLength(254)
    ]),
    message: new FormControl('', [
      Validators.required,
      Validators.maxLength(5000)
    ])
  });

  isSubmitting = false;
  successMessage = '';
  errorMessage = '';

  onSubmit(): void {
    if (this.contactForm.invalid) {
      this.contactForm.markAllAsTouched();
      return;
    }

    this.isSubmitting = true;
    this.successMessage = '';
    this.errorMessage = '';

    this.http.post(
      'https://zwine-seafood-api.onrender.com/api/contact',
      this.contactForm.getRawValue(),
      { responseType: 'text' }
    ).subscribe({
      next: () => {
        this.successMessage = 'Votre message a bien été envoyé.';
        this.contactForm.reset();
        this.isSubmitting = false;
      },
      error: () => {
        this.errorMessage = 'Une erreur est survenue. Veuillez réessayer.';
        this.isSubmitting = false;
      }
    });
  }

}
