import { Component } from '@angular/core';
import { ErrorResponse } from '../../../../models/errorResponse';
import { Usuario } from '../../../../models/usuario';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { UsuariosService } from '../../../../core/services/usuarios.service';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { ReactiveFormsModule } from '@angular/forms';
import { Role } from '../../../../models/role';

@Component({
  selector: 'app-registro-usuario',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './registro-usuario.component.html',
  styleUrl: './registro-usuario.component.css'
})
export class RegistroUsuarioComponent {
  usuarioForm: FormGroup;
  rolesDisponibles: Role[] = [];
  mensajeExito: string = '';
  mensajeError: string = '';
  errores: ErrorResponse = {};
  cargando: boolean = false;
  fuerzaPassword: string = '';

  constructor(
    private fb: FormBuilder,
    private usuarioService: UsuariosService,
    private router: Router
  ) {
    this.usuarioForm = this.createForm();
  }

  ngOnInit(): void {
    this.cargarRoles();
  }

  createForm(): FormGroup {
    return this.fb.group({
      username: ['', [Validators.required, Validators.minLength(4), Validators.maxLength(20)]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      nombre: ['', [Validators.required, Validators.maxLength(50)]],
      roles: [[], [Validators.required]]
    });
  }

  cargarRoles(): void {
    console.log('🔄 Cargando roles...');
    
    this.usuarioService.listarRoles().subscribe({
      next: (roles) => {
        console.log('✅ Roles cargados del backend:', roles);
        this.rolesDisponibles = roles;
      },
      error: (error) => {
        console.error('❌ Error al cargar roles:', error);
        this.rolesDisponibles = [
          { id: 1, name: 'ROLE_ADMIN' },
          { id: 2, name: 'ROLE_USUARIO' },
          { id: 3, name: 'ROLE_TRABAJADOR' }
        ];
      }
    });
  }

  onSubmit(): void {
    if (this.usuarioForm.valid) {
      this.cargando = true;
      const usuario: Usuario = this.usuarioForm.value;

      // ✅ CORRECCIÓN: Limpiar los roles - quitar propiedad 'authority'
      if (usuario.roles && usuario.roles.length > 0) {
        usuario.roles = usuario.roles.map(role => ({
          id: role.id,
          name: role.name
          // ❌ NO incluir 'authority' que viene del backend
        }));
      }

      console.log('📤 Usuario a enviar:', usuario);
      console.log('🎭 Roles limpios:', usuario.roles);

      this.usuarioService.crearUsuario(usuario).subscribe({
        next: (response) => {
          console.log('✅ Respuesta del servidor:', response);
          
          // ✅ CORREGIDO: Verificar si es una respuesta de error
          if (this.isErrorResponse(response)) {
            this.errores = response;
            console.log('❌ Errores en respuesta:', response);
            this.mostrarError('Error al registrar usuario');
          } else {
            // ✅ ÉXITO: El usuario se creó correctamente
            console.log('🎉 Usuario creado exitosamente:', response);
            this.mostrarExito('Usuario TRABAJADOR registrado correctamente');
            this.resetForm();
          }
          this.cargando = false;
        },
        error: (error) => {
          console.error('💥 Error real:', error);
          console.error('📨 Error response:', error.error);
          console.error('🚨 Error status:', error.status);
          
          // Mostrar errores específicos del backend
          if (error.error && typeof error.error === 'object') {
            this.errores = error.error;
            this.mostrarError('Errores en el formulario');
          } else {
            this.mostrarError('Error al registrar usuario: ' + this.obtenerMensajeError(error));
          }
          this.cargando = false;
        }
      });
    } else {
      console.log('❌ Formulario inválido');
      this.marcarControlesComoSucios();
    }
  }

  onRoleChange(event: any, role: Role): void {
    const rolesControl = this.usuarioForm.get('roles');
    if (rolesControl) {
      const currentRoles: Role[] = rolesControl.value || [];
      
      if (event.target.checked) {
        if (!currentRoles.some(r => r.id === role.id)) {
          currentRoles.push(role);
        }
      } else {
        const index = currentRoles.findIndex(r => r.id === role.id);
        if (index > -1) {
          currentRoles.splice(index, 1);
        }
      }
      
      rolesControl.setValue(currentRoles);
      rolesControl.markAsDirty();
      
      console.log('🔘 Roles actualizados:', currentRoles);
    }
  }

  isRoleSelected(role: Role): boolean {
    const currentRoles: Role[] = this.usuarioForm.get('roles')?.value || [];
    return currentRoles.some(r => r.id === role.id);
  }

  getRolDisplayName(roleName: string): string {
    switch(roleName) {
      case 'ROLE_ADMIN':
        return 'Administrador';
      case 'ROLE_TRABAJADOR':
        return 'Trabajador';
      case 'ROLE_USUARIO':
      default:
        return 'Usuario';
    }
  }

  requirements = {
    passwordMinLength: false,
    passwordMayuscula: false,
    passwordNumero: false,
    passwordEspecial: false
  };

  verificarFuerzaPassword(): void {
    const password = this.usuarioForm.get('password')?.value || '';
    
    this.requirements.passwordMinLength = password.length >= 6;
    this.requirements.passwordMayuscula = /[A-Z]/.test(password);
    this.requirements.passwordNumero = /[0-9]/.test(password);
    this.requirements.passwordEspecial = /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(password);
  }

  resetForm(): void {
    this.usuarioForm.reset();
    this.fuerzaPassword = '';
    this.errores = {};
  }

  private mostrarExito(mensaje: string): void {
    this.mensajeExito = mensaje;
    this.mensajeError = '';
    setTimeout(() => this.mensajeExito = '', 5000);
  }

  private mostrarError(mensaje: string): void {
    this.mensajeError = mensaje;
    this.mensajeExito = '';
    setTimeout(() => this.mensajeError = '', 5000);
  }

  private obtenerMensajeError(error: any): string {
    if (error.error?.message) {
      return error.error.message;
    }
    if (typeof error.error === 'string') {
      return error.error;
    }
    if (error.error && typeof error.error === 'object') {
      return 'Revise los errores en el formulario';
    }
    return error.message || 'Error desconocido';
  }

  // ✅ CORREGIDO: Función que identifica correctamente los errores
  private isErrorResponse(response: any): response is ErrorResponse {
    // Si la respuesta tiene 'idUsuario' o 'username', es exitosa (usuario creado)
    if (response && (response.idUsuario || response.username)) {
      return false; // NO es error
    }
    
    // Si tiene propiedades típicas de error, es un ErrorResponse
    return response && (
      response.message !== undefined || 
      response.errors !== undefined ||
      response.timestamp !== undefined
    );
  }

  private marcarControlesComoSucios(): void {
    Object.keys(this.usuarioForm.controls).forEach(key => {
      this.usuarioForm.get(key)?.markAsDirty();
    });
  }

  get f() { return this.usuarioForm.controls; }
}