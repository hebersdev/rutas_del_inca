import { Routes } from '@angular/router';
import { LugaresComponent } from './public/pages/lugares/lugares.component';
import { loginComponent } from './features/auth/login/login.component';
import { PanelAdminComponent } from './features/admin/pages/panel-admin/panel-admin.component';
import { RegistroLugarComponent } from './features/admin/components/registro-lugar/registro-lugar.component';
import { DashboardComponent } from './features/admin/components/dashboard/dashboard.component';
import { RegistroUsuarioComponent } from './features/admin/components/registro-usuario/registro-usuario.component';
import { ConsultaLugarComponent } from './features/admin/components/consulta-lugar/consulta-lugar.component';

export const routes: Routes = [
  { path: '', component: LugaresComponent },
  { path: 'login', component: loginComponent },
  { 
    path: 'administracion', 
    component: PanelAdminComponent,
    children: [
      { path: 'dashboard', component: DashboardComponent },
      { path: 'registroLugar', component: RegistroLugarComponent },
      { path: 'registroLugar/:id', component: RegistroLugarComponent }, // ✅ Ruta para edición
      { path: 'lugaresRegistrados', component: ConsultaLugarComponent }, // ✅ Cambiado a ListaLugaresComponent
      { path: 'registroUsuario', component: RegistroUsuarioComponent },
      { path: 'usuariosRegistrados', component: ConsultaLugarComponent }
    ]
  }
];