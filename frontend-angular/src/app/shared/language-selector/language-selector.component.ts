import { Component, EventEmitter, Input, Output, HostListener, ElementRef } from '@angular/core';
import { CommonModule } from '@angular/common';

export interface LanguageOption {
  label: string;
  value: string;
}

@Component({
  selector: 'app-language-selector',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './language-selector.component.html',
  styleUrl: './language-selector.component.css'
})
export class LanguageSelectorComponent {
  @Input() options: LanguageOption[] = [];
  @Input() selectedValue: string = '';
  @Input() placeholder: string = 'Selecciona un idioma';
  @Output() valueChange = new EventEmitter<string>();

  isOpen = false;

  constructor(private elementRef: ElementRef) {}

  @HostListener('document:click', ['$event'])
  onClickOutside(event: Event): void {
    if (!this.elementRef.nativeElement.contains(event.target)) {
      this.isOpen = false;
    }
  }

  toggleDropdown(): void {
    this.isOpen = !this.isOpen;
  }

  open(): void {
    this.isOpen = true;
  }

  selectOption(value: string): void {
    this.selectedValue = value;
    this.valueChange.emit(value);
    this.isOpen = false;
  }

  getDisplayText(): string {
    if (this.selectedValue) {
      const selected = this.options.find(opt => opt.value === this.selectedValue);
      return selected ? selected.label : this.placeholder;
    }
    return this.placeholder;
  }

  isSelected(value: string): boolean {
    return this.selectedValue === value;
  }
}
