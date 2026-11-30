
import { Component } from '@angular/core';

@Component({
  selector: 'app-root',
  imports: [],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {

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

}
