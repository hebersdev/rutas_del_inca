export interface Boleto {
  id_Boleto?: number;
  id_usuario?: number; 
  id_lugar?: number; 
  usuario?: any;
  lugar?: any;
  nombreLugar?: string;     
  cantidadAdultos: number;
  cantidadNinos: number;
  fechaBoleto: string;
  idiomaTour: string;
  total?: number;
  estadoPago?: string;
  fechaPago?: string;       
  codigoTransaccion?: string; 
  estadoBoleto?: string;      
}