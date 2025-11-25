import { Component, EventEmitter, Input, Output, ElementRef, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';

export interface ParticipantsData {
  adults: number;
  children: number;
}

@Component({
  selector: 'app-participant-selector',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './participant-selector.component.html',
  styleUrl: './participant-selector.component.css'
})
export class ParticipantSelectorComponent {
  @Input() adults: number = 1;
  @Input() children: number = 0;
  
  @Output() participantsChange = new EventEmitter<ParticipantsData>();

  isOpen: boolean = false;

  constructor(private elementRef: ElementRef) {}

  @HostListener('document:click', ['$event'])
  clickOutside(event: Event) {
    const target = event.target as HTMLElement;
    if (!this.elementRef.nativeElement.contains(target) && this.isOpen) {
      this.isOpen = false;
    }
  }

  toggleSelector() {
    this.isOpen = !this.isOpen;
  }

  open(): void {
    this.isOpen = true;
  }

  getDisplayText(): string {
    const adultosLabel = this.adults === 1 ? 'adulto' : 'adultos';
    const ninosLabel = this.children === 1 ? 'niño' : 'niños';

    if (this.children > 0) {
      return `${this.adults} ${adultosLabel}, ${this.children} ${ninosLabel}`;
    }

    return `${this.adults} ${adultosLabel}`;
  }

  increaseAdults(event: Event): void {
    event.stopPropagation();
    if (this.adults < 10) {
      this.adults++;
      this.emitChanges();
    }
  }

  decreaseAdults(event: Event): void {
    event.stopPropagation();
    if (this.adults > 1) {
      this.adults--;
      this.emitChanges();
    }
  }

  increaseChildren(event: Event): void {
    event.stopPropagation();
    if (this.children < 10) {
      this.children++;
      this.emitChanges();
    }
  }

  decreaseChildren(event: Event): void {
    event.stopPropagation();
    if (this.children > 0) {
      this.children--;
      this.emitChanges();
    }
  }

  private emitChanges(): void {
    this.participantsChange.emit({
      adults: this.adults,
      children: this.children
    });
  }
}
