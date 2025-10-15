import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'actividadesFormat'
})
export class ActividadesFormatPipe implements PipeTransform {
  transform(value: any): string {
    console.log('ActividadesFormat input:', value);
    
    // Si es null o undefined
    if (value == null) {
      return 'Actividades no disponibles';
    }
    
    // Si ya es string
    if (typeof value === 'string') {
      return this.formatEnum(value);
    }
    
    // Si es array
    if (Array.isArray(value)) {
      if (value.length === 0) {
        return 'Actividades no disponibles';
      }
      
      // Procesar cada elemento del array
      const actividades = value
        .filter(item => item != null && item !== '')
        .map(item => this.formatEnum(String(item)));
      
      return actividades.length > 0 ? actividades.join(', ') : 'Actividades no disponibles';
    }
    
    // Para otros tipos
    return this.formatEnum(String(value));
  }
  
  private formatEnum(value: string): string {
    if (!value) return '';
    
    return value.toLowerCase()
      .split('_')
      .map(word => word.charAt(0).toUpperCase() + word.slice(1))
      .join(' ');
  }
}