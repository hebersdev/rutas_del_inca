export interface Boleto {
  id_Boleto?: number;
  id_lugar?: number;
  nombreLugar?: string;
  cantidadAdultos: number;
  cantidadNinos: number;
  fechaBoleto: string;
  idiomaTour: string;
  total?: number;
  estadoPago?: string;
}