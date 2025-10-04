import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, FormArray, FormControl, ReactiveFormsModule, AbstractControl, FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { CategoriaLugar } from '../../../../models/categoriaLugar';
import { IdiomaTour } from '../../../../models/idiomaTour';
import { ActividadLugar } from '../../../../models/actividadLugar'; // ✅ Asegúrate de importar
import { LugaresService } from '../../../../core/services/lugares.service';
import { CreateLugarRequest, Lugar } from '../../../../models/lugar';

@Component({
  selector: 'app-registro-lugar',
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './registro-lugar.component.html',
  styleUrls: ['./registro-lugar.component.css']
})
export class RegistroLugarComponent implements OnInit {


  
  lugarForm: FormGroup;
  categorias = Object.values(CategoriaLugar);
  actividades = Object.keys(ActividadLugar).filter(key => 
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
      guia: ['', [Validators.required, Validators.minLength(5), Validators.maxLength(50)]],
      categoriaLugar: this.fb.array([], [Validators.required]),
      actividadesLugar: this.fb.array([], [Validators.required]), // ✅ NUEVO
      precio: [0, [Validators.required, Validators.min(0)]],
      duracionTour: [1, [Validators.required, Validators.min(1)]],
      idiomasTour: this.fb.array([], [Validators.required]),
      imagenUrl: ['', [Validators.pattern('https?://.+')]],
      informacionImportante: ['', [Validators.required, Validators.maxLength(1000)]],
      noAptoPara: ['', [Validators.maxLength(500)]],
      puntoEncuentro: ['', [Validators.required, Validators.maxLength(300)]],
      linkDireccion: ['', [Validators.required, Validators.pattern('https?://.+'), Validators.maxLength(500)]]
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
      guia: lugar.guia,
      precio: lugar.precio,
      duracionTour: lugar.duracionTour,
      imagenUrl: lugar.imagenUrl || '',
      informacionImportante: lugar.informacionImportante || '',
      noAptoPara: lugar.noAptoPara || '',
      puntoEncuentro: lugar.puntoEncuentro || '',
      linkDireccion: lugar.linkDireccion || ''
    });

    const categoriasArray = this.lugarForm.get('categoriaLugar') as FormArray;
    categoriasArray.clear();
    lugar.categoriaLugar?.forEach(cat => {
      categoriasArray.push(new FormControl(cat));
    });

    const actividadesArray = this.lugarForm.get('actividadesLugar') as FormArray;
    actividadesArray.clear();
    lugar.actividadLugar?.forEach(act => {
      actividadesArray.push(new FormControl(act));
    });

    const idiomasArray = this.lugarForm.get('idiomasTour') as FormArray;
    idiomasArray.clear();
    lugar.idiomasTour?.forEach(idioma => {
      idiomasArray.push(new FormControl(idioma));
    });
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
      ...formValue,
      categoriaLugar: formValue.categoriaLugar || [],
      actividadesLugar: formValue.actividadesLugar || [], 
      idiomasTour: formValue.idiomasTour || []
    };

    if (this.isEditMode && this.lugarId) {
      this.lugaresService.actualizarLugar(this.lugarId, lugarData as Lugar).subscribe({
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

  resetForm(): void {
    this.lugarForm.reset();
    (this.lugarForm.get('categoriaLugar') as FormArray).clear();
    (this.lugarForm.get('actividadesLugar') as FormArray).clear(); // ✅ NUEVO
    (this.lugarForm.get('idiomasTour') as FormArray).clear();
    this.lugarForm.patchValue({
      precio: 0,
      duracionTour: 1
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

  get nombre() { 
    return this.lugarForm.get('nombre'); 
  }
  get descripcion() { 
    return this.lugarForm.get('descripcion'); 
  }
  get guia() { 
    return this.lugarForm.get('guia'); 
  }
  get categoriaLugarArray() { 
    return this.lugarForm.get('categoriaLugar') as FormArray; 
  }
  get actividadesLugarArray() { 
    return this.lugarForm.get('actividadesLugar') as FormArray; 
  } 
  get precio() { return this.lugarForm.get('precio'); 

  }
  get duracionTour() { 
    return this.lugarForm.get('duracionTour'); 
  }
  get idiomasTourArray() {
    return this.lugarForm.get('idiomasTour') as FormArray; 
  }
  get imagenUrl() { 
    return this.lugarForm.get('imagenUrl'); 
  }
  get informacionImportante() { 
    return this.lugarForm.get('informacionImportante'); 
  }
  get noAptoPara() { 
    return this.lugarForm.get('noAptoPara'); 
  }
  get puntoEncuentro() { 
    return this.lugarForm.get('puntoEncuentro'); 
  }
  get linkDireccion() { 
    return this.lugarForm.get('linkDireccion'); 
  }
}