import { Component, EventEmitter, Input, Output, OnInit, HostListener, ElementRef } from '@angular/core';
import { CommonModule } from '@angular/common';

export interface DateSelection {
  date: Date;
  formattedDate: string;
}

@Component({
  selector: 'app-date-picker',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './date-picker.component.html',
  styleUrl: './date-picker.component.css'
})
export class DatePickerComponent implements OnInit {
  @Input() selectedDate: Date | null = null;
  @Input() minDate: Date = new Date();
  @Input() placeholder: string = 'Seleccionar fecha';
  @Output() dateChange = new EventEmitter<DateSelection>();

  isOpen = false;
  currentMonth: Date = new Date();
  nextMonthDisplay: Date = new Date();
  calendarDays: (Date | null)[][] = [];
  nextMonthDays: (Date | null)[][] = [];
  
  monthNames = [
    'Enero', 'Febrero', 'Marzo', 'Abril', 'Mayo', 'Junio',
    'Julio', 'Agosto', 'Septiembre', 'Octubre', 'Noviembre', 'Diciembre'
  ];
  
  dayNames = ['Dom', 'Lun', 'Mar', 'Mié', 'Jue', 'Vie', 'Sáb'];

  constructor(private elementRef: ElementRef) {}

  ngOnInit(): void {
    if (this.selectedDate) {
      this.currentMonth = new Date(this.selectedDate);
    }
    this.generateCalendar();
  }

  @HostListener('document:click', ['$event'])
  onClickOutside(event: Event): void {
    if (!this.elementRef.nativeElement.contains(event.target)) {
      this.isOpen = false;
    }
  }

  toggleCalendar(): void {
    this.isOpen = !this.isOpen;
    if (this.isOpen) {
      this.generateCalendars();
    }
  }

  open(): void {
    this.isOpen = true;
    this.generateCalendars();
  }

  generateCalendars(): void {
    this.generateCalendar();
    this.generateNextMonthCalendar();
  }

  generateNextMonthCalendar(): void {
    this.nextMonthDisplay = new Date(
      this.currentMonth.getFullYear(),
      this.currentMonth.getMonth() + 1,
      1
    );

    const year = this.nextMonthDisplay.getFullYear();
    const month = this.nextMonthDisplay.getMonth();
    
    const firstDay = new Date(year, month, 1);
    const lastDay = new Date(year, month + 1, 0);
    
    const startingDayOfWeek = firstDay.getDay();
    const daysInMonth = lastDay.getDate();
    
    this.nextMonthDays = [];
    let week: (Date | null)[] = [];
    
    for (let i = 0; i < startingDayOfWeek; i++) {
      week.push(null);
    }
    
    for (let day = 1; day <= daysInMonth; day++) {
      week.push(new Date(year, month, day));
      
      if (week.length === 7) {
        this.nextMonthDays.push(week);
        week = [];
      }
    }
    
    if (week.length > 0) {
      while (week.length < 7) {
        week.push(null);
      }
      this.nextMonthDays.push(week);
    }
  }

  generateCalendar(): void {
    const year = this.currentMonth.getFullYear();
    const month = this.currentMonth.getMonth();
    
    const firstDay = new Date(year, month, 1);
    const lastDay = new Date(year, month + 1, 0);
    
    const startingDayOfWeek = firstDay.getDay();
    const daysInMonth = lastDay.getDate();
    
    this.calendarDays = [];
    let week: (Date | null)[] = [];
    
    for (let i = 0; i < startingDayOfWeek; i++) {
      week.push(null);
    }
    
    for (let day = 1; day <= daysInMonth; day++) {
      week.push(new Date(year, month, day));
      
      if (week.length === 7) {
        this.calendarDays.push(week);
        week = [];
      }
    }
    
    if (week.length > 0) {
      while (week.length < 7) {
        week.push(null);
      }
      this.calendarDays.push(week);
    }
  }

  previousMonth(): void {
    this.currentMonth = new Date(
      this.currentMonth.getFullYear(),
      this.currentMonth.getMonth() - 1,
      1
    );
    this.generateCalendars();
  }

  nextMonth(): void {
    this.currentMonth = new Date(
      this.currentMonth.getFullYear(),
      this.currentMonth.getMonth() + 1,
      1
    );
    this.generateCalendars();
  }

  selectDate(date: Date | null): void {
    if (!date || this.isDateDisabled(date)) return;
    
    this.selectedDate = date;
    const formattedDate = this.formatDate(date);
    
    this.dateChange.emit({
      date: date,
      formattedDate: formattedDate
    });
    
    this.isOpen = false;
  }

  isDateDisabled(date: Date): boolean {
    if (!this.minDate) return false;
    
    const dateOnly = new Date(date.getFullYear(), date.getMonth(), date.getDate());
    const minDateOnly = new Date(this.minDate.getFullYear(), this.minDate.getMonth(), this.minDate.getDate());
    
    return dateOnly <= minDateOnly;
  }

  isSelectedDate(date: Date | null): boolean {
    if (!date || !this.selectedDate) return false;
    
    return date.getDate() === this.selectedDate.getDate() &&
           date.getMonth() === this.selectedDate.getMonth() &&
           date.getFullYear() === this.selectedDate.getFullYear();
  }

  formatDate(date: Date): string {
    const day = date.getDate();
    const month = this.monthNames[date.getMonth()].substring(0, 3);
    const year = date.getFullYear().toString().substring(2);
    
    return `${day} ${month} ${year}`;
  }

  getDisplayText(): string {
    if (this.selectedDate) {
      return this.formatDate(this.selectedDate);
    }
    return this.placeholder;
  }

  get currentMonthYear(): string {
    return `${this.monthNames[this.currentMonth.getMonth()]} ${this.currentMonth.getFullYear()}`;
  }

  get nextMonthYear(): string {
    return `${this.monthNames[this.nextMonthDisplay.getMonth()]} ${this.nextMonthDisplay.getFullYear()}`;
  }

  canGoPrevious(): boolean {
    if (!this.minDate) return true;
    
    const prevMonth = new Date(
      this.currentMonth.getFullYear(),
      this.currentMonth.getMonth() - 1,
      1
    );
    
    return prevMonth >= new Date(this.minDate.getFullYear(), this.minDate.getMonth(), 1);
  }
}
