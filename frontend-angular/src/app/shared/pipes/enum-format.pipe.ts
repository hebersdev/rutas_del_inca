import { Pipe, PipeTransform } from '@angular/core';

@Pipe({ name: 'enumFormat' })
export class EnumFormatPipe implements PipeTransform {
  transform(value: string): string {
    if (!value) return '';
    return value
      .toLowerCase()
      .replace(/_/g, ' ')
      .replace(/^\w|\s\w/g, c => c.toUpperCase());  
  }
}