export interface Reserva {
  id: number;
  lugarId: number;
  fecha: string; // ISO date YYYY-MM-DD
  horario: string; // HH:mm
  adultos: number;
  ninos: number;
  estado: 'CREADA' | 'PAGADA' | 'CANCELADA';
  metodoPago?: 'PAYPAL' | 'YAPE' | 'PLIN' | 'TARJETA';
  montoTotal: number;
  codigoPago?: string;
}

export interface CrearReservaRequest {
  lugarId: number;
  fecha: string;
  horario: string;
  adultos: number;
  ninos: number;
}
