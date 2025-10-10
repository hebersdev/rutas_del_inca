import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'precioFormateado'
})
export class PrecioFormateadoPipe implements PipeTransform {
  transform(value: number): string {
    return value != null ? value.toFixed(2) : 'No disponible';
  }
}