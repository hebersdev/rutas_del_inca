import { Routes } from '@angular/router';
import { LugaresComponent } from './public/pages/lugares/lugares.component';
import { PanelAdminComponent } from './features/admin/pages/panel-admin/panel-admin.component';
import { RegistroLugarComponent } from './features/admin/components/registro-lugar/registro-lugar.component';
import { DashboardComponent } from './features/admin/components/dashboard/dashboard.component';
import { RegistroUsuarioComponent } from './features/admin/components/registro-usuario/registro-usuario.component';
import { ConsultaLugarComponent } from './features/admin/components/consulta-lugar/consulta-lugar.component';
import { ConsultaUsuarioComponent } from './features/admin/components/consulta-usuario/consulta-usuario.component';
import { DetalleLugarComponent } from './public/pages/detalle-lugar/detalle-lugar.component';
import { AdminGuard } from './features/auth/admin.guard';
import { LoginComponent } from './features/auth/login/login.component';
import { VerificarComprobanteComponent } from './features/comprobantes/verificar-comprobante/verificar-comprobante.component';
import { TrabajadorGuard } from './features/auth/trabajador.guard';
import { BoletoPagoComponent } from './features/boleto-pago/boleto-pago.component';
import { AutenticacionExternaComponent } from './features/auth/login/autenticacion-externa/autenticacion-externa.component';
import { MisBoletosComponent } from './features/boletos/mis-boletos/mis-boletos.component';

export const routes: Routes = [
  { path: '', component: LugaresComponent },
  { path: 'login', component: LoginComponent },
  { path: 'auth/externa', component: AutenticacionExternaComponent},
  { path: 'lugares/:id', component: DetalleLugarComponent },
  { path: 'boleto-pago', component: BoletoPagoComponent },
  { path: 'mis-boletos', component: MisBoletosComponent },

  {
    path: 'verificar-comprobante',
    component: VerificarComprobanteComponent, canActivate: [TrabajadorGuard]
  },

  {
    path: 'administracion',
    component: PanelAdminComponent, canActivate: [AdminGuard],
    children: [
      { path: 'dashboard', component: DashboardComponent },
      { path: 'registroLugar', component: RegistroLugarComponent },
      { path: 'registroLugar/:id', component: RegistroLugarComponent },
      { path:'registroUsuario/:id', component: RegistroUsuarioComponent},
      { path: 'lugaresRegistrados', component: ConsultaLugarComponent },
      { path: 'registroUsuario', component: RegistroUsuarioComponent },
      { path: 'usuariosRegistrados', component: ConsultaUsuarioComponent },
      { path: 'verificar-comprobante', component: VerificarComprobanteComponent },

    ]
  }
];
