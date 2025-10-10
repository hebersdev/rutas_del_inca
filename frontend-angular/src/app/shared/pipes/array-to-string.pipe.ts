import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'arrayToString'
})
export class ArrayToStringPipe implements PipeTransform {
  transform(value: any, property?: string, separator: string = ', '): string {
    if (!Array.isArray(value) || value.length === 0) {
      return 'Sin datos';
    }

    // Array de strings
    if (typeof value[0] === 'string') {
      return value.join(separator);
    }

    // Array de objetos con campo específico
    if (property && typeof value[0] === 'object') {
      const result = value.map(v => v[property]).filter(Boolean);
      return result.length ? result.join(separator) : 'Sin datos';
    }

    return 'Sin datos';
  }
}