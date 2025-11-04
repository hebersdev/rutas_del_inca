import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'actividadesFormat'
})
export class ActividadesFormatPipe implements PipeTransform {
  transform(value: any): string {
    console.log('ActividadesFormat input:', value);
    
    if (value == null) {
      return 'Actividades no disponibles';
    }
    
    if (typeof value === 'string') {
      return this.formatEnum(value);
    }
        if (Array.isArray(value)) {
      if (value.length === 0) {
        return 'Actividades no disponibles';
      }
      
      const actividades = value
        .filter(item => item != null && item !== '')
        .map(item => this.formatEnum(String(item)));
      
      return actividades.length > 0 ? actividades.join(', ') : 'Actividades no disponibles';
    }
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