import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { Lugar } from '../../../models/lugar';
import { LugaresService } from '../../../core/services/lugares.service';
import { FooterComponent } from '../../../shared/footer/footer.component';
import { HeaderComponent } from '../../../shared/header/header.component';
import { AuthService } from '../../../features/auth/auth.service';

@Component({
  selector: 'app-lugares',
  standalone: true,
  imports: [
    CommonModule,
    FooterComponent,
    HeaderComponent,
  ],
  templateUrl: './lugares.component.html',
  styleUrls: ['./lugares.component.css', '../../../../styles.css']
})
export class LugaresComponent implements OnInit {

  lugares: Lugar[] = [];

  categorias = [
    { nombre: 'Cultural', imagen: 'cultural.webp', titulo: 'Tu próxima aventura cultural comienza aquí', subtitulo: 'Experiencias culturales inolvidables', descripcion: 'Explora la historia, arte y tradiciones de cada destino', icono: 'fa-solid fa-torii-gate'},
    { nombre: 'Gastronomia', imagen: 'gastronomia.webp', titulo: 'Explora el mundo a través de su cocina', subtitulo: 'Experiencias gastronómicas inolvidables', descripcion: 'Saborea los platos típicos y la cocina local', icono: 'fa-solid fa-utensils'},
    { nombre: 'Naturaleza', imagen: 'naturaleza.webp', titulo: 'Conecta con la esencia de la naturaleza', subtitulo: 'Experiencias inolvidables en la naturaleza', descripcion: 'Conecta con paisajes naturales impresionantes', icono: 'fa-solid fa-tree'},
    { nombre: 'Aventura', imagen: 'aventura.webp', titulo: 'Adrenalina, naturaleza y emoción', subtitulo: 'Aventuras que elevan el nivel', descripcion: 'Vive la experiencia y déjate llevar por la adrenalina', icono: 'fa-solid fa-person-hiking' },
    { nombre: 'Deporte', imagen: 'deporte.webp', titulo: 'Vive el deporte alrededor del mundo', subtitulo: 'Aventuras deportivas en destinos icónicos', descripcion: 'Vive la adrenalina de las actividades al aire libre', icono: 'fa-regular fa-futbol'}
  ];

  categoriaSeleccionada = this.categorias[0];
  private oauthProcesado = false;

  constructor(
    private lugaresService: LugaresService,
    private router: Router,
    private route: ActivatedRoute,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.procesarOAuth();
    this.cargarLugaresPorCategoria(this.categoriaSeleccionada.nombre.toUpperCase());
  }

  private procesarOAuth(): void {
    this.route.queryParams.subscribe(params => {
      const token = params['token'];
      const email = params['email'];
      const nombre = params['nombre'];
      const auth = params['auth'];

      if (token && auth === 'google' && !this.oauthProcesado) {
        this.oauthProcesado = true;
        
        this.autenticarUsuarioOAuth(token, email, nombre);
      }
    });
  }

  private autenticarUsuarioOAuth(token: string, email: string, nombre: string): void {
    try {
      this.authService.guardarToken(token);
      
      const usuario = {
        email: email,
        nombre: nombre,
        proveedor: 'google'
      };
      localStorage.setItem('usuario', JSON.stringify(usuario));


      this.router.navigate([], {
        relativeTo: this.route,
        queryParams: {},
        replaceUrl: true
      });

    } catch (error) {
      this.oauthProcesado = false;
    }
  }

  cargarLugaresPorCategoria(categoria: string): void {
    this.lugaresService.listarLugaresPorCategoria(categoria).subscribe({
      next: (data) => {
        this.lugares = data;
      },
      error: (err) => {
        console.error('Error al cargar lugares por categoría', err);
      },
    });
  }

  getActiveIndex(): number {
    return this.categorias.findIndex(cat => cat.nombre === this.categoriaSeleccionada.nombre);
  }
  
  posicionSlider = 0;
  
  cambiarCategoria(categoria: any): void {
    this.categoriaSeleccionada = categoria;
    this.cargarLugaresPorCategoria(categoria.nombre.toUpperCase());
  }

  verDetalles(lugar: Lugar): void {
    // Usar slug si está disponible, sino usa ID para compatibilidad
    const param = lugar.slug || lugar.id_lugar;
    this.router.navigate(['/lugares', param]);
  }
}