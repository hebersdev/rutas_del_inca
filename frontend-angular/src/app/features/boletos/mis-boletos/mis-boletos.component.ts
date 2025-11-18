import { Component, OnInit } from '@angular/core';
import { BoletoService } from '../../../core/services/boleto.service';
import { CommonModule } from '@angular/common';
import { HeaderComponent } from '../../../shared/header/header.component';
import { FooterComponent } from '../../../shared/footer/footer.component';
import { FormsModule } from '@angular/forms';
import { CategoriaLugar } from '../../../models/categoriaLugar';

@Component({
  selector: 'app-mis-boletos',
  standalone: true,
  imports: [CommonModule, HeaderComponent, FooterComponent, FormsModule],
  templateUrl: './mis-boletos.component.html',
  styleUrls: ['./mis-boletos.component.css']
})
export class MisBoletosComponent implements OnInit {

  boletos: any[] = [];
  boletosFiltrados: any[] = [];

  categoriasDisponibles: string[] = Object.values(CategoriaLugar);
  categoriasSeleccionadas: string[] = [];

  mostrarFiltroCategoria: boolean = false;
  terminoBusqueda: string = '';

  constructor(private boletoService: BoletoService) {}

  ngOnInit(): void {
    this.boletoService.ObtenerMisBoletos().subscribe(data => {
      this.boletos = data.map(b => ({
        ...b,
        expirado: new Date(b.fechaBoleto) < new Date()
      }));

      this.boletosFiltrados = [...this.boletos];
    });
  }

  formatearIdioma(idioma: string): string {
    if (!idioma) return 'No especificado';
    return idioma.charAt(0).toUpperCase() + idioma.slice(1).toLowerCase();
  }

  formatearCategoria(categoria: string): string {
    if (!categoria) return 'No especificado';
    return categoria.charAt(0).toUpperCase() + categoria.slice(1).toLowerCase();
  }

  alternarFiltro() {
    this.mostrarFiltroCategoria = !this.mostrarFiltroCategoria;
  }

  seleccionarCategoria(cat: string) {
    if (this.categoriasSeleccionadas.includes(cat)) {
      this.categoriasSeleccionadas = this.categoriasSeleccionadas.filter(c => c !== cat);
    } else {
      this.categoriasSeleccionadas.push(cat);
    }
  }

  aplicarFiltros() {
    let resultado = [...this.boletos];

    if (this.categoriasSeleccionadas.length > 0) {
      resultado = resultado.filter(boleto => {
        const categoriaBoleto = boleto.lugar?.categoriaLugar;
        const categoriaSafe = categoriaBoleto ? categoriaBoleto.toString() : '';
        
        return this.categoriasSeleccionadas.some(catSeleccionada => 
          categoriaSafe.toUpperCase() === catSeleccionada.toUpperCase()
        );
      });
    }

    if (this.terminoBusqueda.trim()) {
      const termino = this.terminoBusqueda.toLowerCase().trim();
      resultado = resultado.filter(boleto => {
        const nombre = boleto.lugar?.nombre?.toLowerCase() || '';
        const categoria = boleto.lugar?.categoriaLugar?.toString().toLowerCase() || '';
        const idioma = boleto.idiomaTour?.toLowerCase() || '';
        
        return nombre.includes(termino) || categoria.includes(termino) || idioma.includes(termino);
      });
    }

    this.boletosFiltrados = resultado;
    this.mostrarFiltroCategoria = false;
  }

  limpiarFiltro() {
    this.categoriasSeleccionadas = [];
    this.terminoBusqueda = '';
    this.boletosFiltrados = [...this.boletos];
    this.mostrarFiltroCategoria = false;
  }

  aplicarBusqueda() {
    this.aplicarFiltros();
  }

  descargarComprobante(id_Boleto: number) {
    this.boletoService.generarComprobante(id_Boleto).subscribe((blob: Blob) => {
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `comprobante-${id_Boleto}.pdf`;
      a.click();
      window.URL.revokeObjectURL(url);
    });
  }

  eliminarBoleto(id_Boleto: number) {
    if (!confirm("¿Seguro que deseas eliminar este boleto?")) return;

    this.boletoService.eliminarBoleto(id_Boleto).subscribe(() => {
      this.boletos = this.boletos.filter(b => b.id_Boleto !== id_Boleto);
      this.aplicarFiltros();
    });
  }
}