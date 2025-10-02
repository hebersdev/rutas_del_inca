import { Routes } from '@angular/router';
import { loginComponent } from './auth/login/login.component';
import { LugaresComponent } from './public/pages/lugares/lugares.component';

export const routes: Routes = [
  {path: '', component: LugaresComponent},
  {path: 'login', component: loginComponent },

];

