import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, FormArray, FormControl, ReactiveFormsModule, AbstractControl, FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { CategoriaLugar } from '../../../../models/categoriaLugar';
import { IdiomaTour } from '../../../../models/idiomaTour';
import { LugaresService } from '../../../../core/services/lugares.service';
import { CreateLugarRequest, Lugar } from '../../../../models/lugar';
import { EnumFormatPipe } from '../../../../shared/pipes/enum-format.pipe';
import { actividadesLugar } from '../../../../models/actividadLugar';

@Component({
  selector: 'app-registro-lugar',
  imports: [CommonModule, ReactiveFormsModule, FormsModule, EnumFormatPipe],
  templateUrl: './registro-lugar.component.html',
  styleUrls: ['./registro-lugar.component.css']
})
export class RegistroLugarComponent implements OnInit {
  
  lugarForm: FormGroup;
  categorias = Object.values(CategoriaLugar);
  actividades = Object.keys(actividadesLugar).filter(key => 
  isNaN(Number(key))); 
  idiomas = Object.values(IdiomaTour);
  submitted = false;
  loading = false;
  successMessage = '';
  errorMessage = '';
  isEditMode = false;
  lugarId: number | null = null;
  

  constructor(
    private fb: FormBuilder,
    private lugaresService: LugaresService,
    private route: ActivatedRoute,
    private router: Router
  ) {
    this.lugarForm = this.createForm();
  }

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      const id = params.get('id');
      if (id) {
        this.isEditMode = true;
        this.lugarId = +id;
        this.cargarLugarParaEditar(this.lugarId);
      }
    });
  }

  createForm(): FormGroup {
    return this.fb.group({
      nombre: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(100)]],
      descripcion: ['', [Validators.maxLength(2000)]],
      categoriaLugar: this.fb.array([], [Validators.required]),
      actividadesLugar: this.fb.array([], [Validators.required]),
      precio: [0, [Validators.required, Validators.min(0)]],
      duracionTour: [1, [Validators.required, Validators.min(1)]],
      idiomasTour: this.fb.array([], [Validators.required]),
      imagenUrl: ['', [Validators.pattern('https?://.+')]],
      detalle: ['', [Validators.required, Validators.maxLength(5000)]],
      actividadesProgramadas: this.fb.array([]), 
      permitido: this.fb.array([]), 
      noPermitido: this.fb.array([]),
      noAptoPara: this.fb.array([]),
      incluye: this.fb.array([], [Validators.required]), 
      linkDireccion: ['', [Validators.required, Validators.pattern('https?://.+'), Validators.maxLength(500)]],
      controlCupos: [false],
      stockAdulto: [0, [Validators.min(0)]],
      stockNino: [0, [Validators.min(0)]]
    });
  }

  cargarLugarParaEditar(id: number): void {
    this.loading = true;
    this.lugaresService.obtenerLugarPorId(id).subscribe({
      next: (lugar) => {
        this.cargarDatosEnFormulario(lugar);
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = 'Error al cargar el lugar: ' + error.message;
        this.loading = false;
        console.error('Error:', error);
      }
    });
  }

  cargarDatosEnFormulario(lugar: Lugar): void {
    this.lugarForm.patchValue({
      nombre: lugar.nombre,
      descripcion: lugar.descripcion,
      precio: lugar.precio,
      duracionTour: lugar.duracionTour,
      imagenUrl: lugar.imagenUrl || '',
      detalle: lugar.detalle || '',
      linkDireccion: lugar.linkDireccion || '',
      controlCupos: lugar.controlCupos || false,
      stockAdulto: lugar.stockAdulto || 0,
      stockNino: lugar.stockNino || 0
    });

    this.cargarArrayForm('categoriaLugar', lugar.categoriaLugar);
    this.cargarArrayForm('actividadesLugar', lugar.actividadesLugar);
    this.cargarArrayForm('idiomasTour', lugar.idiomasTour);
    this.cargarArrayForm('actividadesProgramadas', lugar.actividadesProgramadas);
    this.cargarArrayForm('permitido', lugar.permitido);
    this.cargarArrayForm('noPermitido', lugar.noPermitido);
    this.cargarArrayForm('noAptoPara', lugar.noAptoPara);
    this.cargarArrayForm('incluye', lugar.incluye);
  }

  private cargarArrayForm(controlName: string, data: any[] | undefined): void {
    const formArray = this.lugarForm.get(controlName) as FormArray;
    formArray.clear();
    if (data && data.length > 0) {
      data.forEach(item => {
        formArray.push(new FormControl(item));
      });
    }
  }

  onCheckboxChange(event: any, arrayName: string): void {
    const formArray = this.lugarForm.get(arrayName) as FormArray;
    const value = event.target.value;
    
    if (event.target.checked) {
      formArray.push(new FormControl(value));
    } else {
      const index = formArray.controls.findIndex((control: AbstractControl) => {
        return control.value === value;
      });
      
      if (index >= 0) {
        formArray.removeAt(index);
      }
    }
  }

  isChecked(value: string, arrayName: string): boolean {
    const formArray = this.lugarForm.get(arrayName) as FormArray;
    return formArray.controls.some((control: AbstractControl) => control.value === value);
  }

  onSubmit(): void {
    this.submitted = true;
    
    if (this.lugarForm.invalid) {
      console.log('Formulario inválido', this.lugarForm.errors);
      return;
    }

    this.loading = true;
    
    const formValue = this.lugarForm.value;
    const lugarData: CreateLugarRequest = {
      nombre: formValue.nombre,
      descripcion: formValue.descripcion,
      categoriaLugar: formValue.categoriaLugar || [],
      precio: formValue.precio,
      duracionTour: formValue.duracionTour,
      idiomasTour: formValue.idiomasTour || [],
      detalle: formValue.detalle,
      actividadesProgramadas: formValue.actividadesProgramadas || [],
      imagenUrl: formValue.imagenUrl,
      actividadesLugar: formValue.actividadesLugar || [],
      permitido: formValue.permitido || [],
      noAptoPara: formValue.noAptoPara || [],
      incluye: formValue.incluye || [],
      linkDireccion: formValue.linkDireccion,
      controlCupos: formValue.controlCupos || false,
      stockAdulto: formValue.stockAdulto || 0,
      stockNino: formValue.stockNino || 0
    };

    if (this.isEditMode && this.lugarId) {
      // Para actualizar, necesitamos convertir a Lugar (agregar id_lugar)
      const lugarActualizado: Lugar = {
        id_lugar: this.lugarId,
        ...lugarData,
        noPermitido: formValue.noPermitido || [] // Agregar noPermitido que falta en CreateLugarRequest
      };
      
      this.lugaresService.actualizarLugar(this.lugarId, lugarActualizado).subscribe({
        next: (lugar) => {
          this.loading = false;
          this.successMessage = `Lugar "${lugar.nombre}" actualizado exitosamente!`;
          setTimeout(() => {
            this.router.navigate(['/administracion/lugaresRegistrados']);
          }, 2000);
        },
        error: (error) => {
          this.loading = false;
          this.errorMessage = 'Error al actualizar el lugar: ' + (error.error?.message || error.message);
          console.error('Error completo:', error);
          setTimeout(() => this.errorMessage = '', 5000);
        }
      });
    } else {
      this.lugaresService.guardarLugar(lugarData).subscribe({
        next: (lugar) => {
          this.loading = false;
          this.successMessage = `Lugar "${lugar.nombre}" registrado exitosamente!`;
          this.resetForm();
          this.submitted = false;
          setTimeout(() => this.successMessage = '', 5000);
        },
        error: (error) => {
          this.loading = false;
          this.errorMessage = 'Error al registrar el lugar: ' + (error.error?.message || error.message);
          console.error('Error completo:', error);
          setTimeout(() => this.errorMessage = '', 5000);
        }
      });
    }
  }

  agregarIncluyeItem(): void {
    this.incluyeArray.push(this.fb.control('', [Validators.required, Validators.maxLength(300)]));
  }

  eliminarIncluyeItem(index: number): void {
    this.incluyeArray.removeAt(index);
  }

  agregarActividadProgramada(): void {
    this.actividadesProgramadasArray.push(
      this.fb.control('', [Validators.required, Validators.maxLength(500)])
    );
  }
  
  eliminarActividadProgramada(index: number): void {
    this.actividadesProgramadasArray.removeAt(index);
  }

  agregarNoAptoPara(): void {
    this.noAptoParaArray.push(this.fb.control('', [Validators.required, Validators.maxLength(500)]));
  }
  
  eliminarNoAptoPara(index: number): void {
    this.noAptoParaArray.removeAt(index);
  }

  agregarPermitido(): void {
    this.permitidoArray.push(this.fb.control('', [Validators.required, Validators.maxLength(300)]));
  }

  eliminarPermitido(index: number): void {
    this.permitidoArray.removeAt(index);
  }

  agregarNoPermitido(): void {
    this.noPermitidoArray.push(this.fb.control('', [Validators.required, Validators.maxLength(300)]));
  }

  eliminarNoPermitido(index: number): void {
    this.noPermitidoArray.removeAt(index);
  }

  resetForm(): void {
    this.lugarForm.reset({
      precio: 0,
      duracionTour: 1,
      controlCupos: false,
      stockAdulto: 0,
      stockNino: 0
    });
    
    // Limpiar todos los arrays
    ['categoriaLugar', 'actividadesLugar', 'idiomasTour', 'actividadesProgramadas', 
     'permitido', 'noPermitido', 'noAptoPara', 'incluye'].forEach(arrayName => {
      (this.lugarForm.get(arrayName) as FormArray).clear();
    });
    
    this.submitted = false;
  }

  cancelar(): void {
    this.router.navigate(['/administracion/lugaresRegistrados']);
  }

  hasError(controlName: string, errorName: string): boolean {
    const control = this.lugarForm.get(controlName);
    return control ? control.hasError(errorName) && (control.dirty || control.touched || this.submitted) : false;
  }

  getErrorMessage(controlName: string): string {
    const control = this.lugarForm.get(controlName);
    if (control && control.errors) {
      if (control.errors['required']) return 'Este campo es obligatorio';
      if (control.errors['minlength']) return `Mínimo ${control.errors['minlength'].requiredLength} caracteres`;
      if (control.errors['maxlength']) return `Máximo ${control.errors['maxlength'].requiredLength} caracteres`;
      if (control.errors['min']) return `El valor mínimo es ${control.errors['min'].min}`;
      if (control.errors['pattern']) return 'Formato inválido';
    }
    return '';
  }

  get nombre() { return this.lugarForm.get('nombre'); }
  get descripcion() { return this.lugarForm.get('descripcion'); }
  get categoriaLugarArray() { return this.lugarForm.get('categoriaLugar') as FormArray; }
  get actividadesProgramadasArray(): FormArray { return this.lugarForm.get('actividadesProgramadas') as FormArray; }
  get actividadesLugarArray() { return this.lugarForm.get('actividadesLugar') as FormArray; }
  get precio() { return this.lugarForm.get('precio'); }
  get duracionTour() { return this.lugarForm.get('duracionTour'); }
  get idiomasTourArray() { return this.lugarForm.get('idiomasTour') as FormArray; }
  get imagenUrl() { return this.lugarForm.get('imagenUrl'); }
  get detalle() { return this.lugarForm.get('detalle'); }
  get permitidoArray(): FormArray { return this.lugarForm.get('permitido') as FormArray; }
  get noPermitidoArray(): FormArray { return this.lugarForm.get('noPermitido') as FormArray; }
  get noAptoParaArray(): FormArray { return this.lugarForm.get('noAptoPara') as FormArray; }
  get incluyeArray(): FormArray { return this.lugarForm.get('incluye') as FormArray; }
  get linkDireccion() { return this.lugarForm.get('linkDireccion'); }
  get controlCupos() { return this.lugarForm.get('controlCupos'); }
  get stockAdulto() { return this.lugarForm.get('stockAdulto'); }
  get stockNino() { return this.lugarForm.get('stockNino'); }
}