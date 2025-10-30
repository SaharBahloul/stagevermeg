import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Routes } from '@angular/router';

import { FileComparatorComponent } from './file-comparator.component';
import { LayoutComponent } from '../shared/layout/layout.component';
import { NgxPaginationModule } from 'ngx-pagination';
import { FormsModule } from '@angular/forms';


const routes: Routes = [
  {
    path: '',
    component: LayoutComponent,
    children: [
      { path: '', component: FileComparatorComponent }
    ]
  }
];

@NgModule({
  declarations: [
    FileComparatorComponent
  ],
  imports: [
    CommonModule,
    RouterModule.forChild(routes),
    RouterModule,
    NgxPaginationModule,
    FormsModule,

  ]
})
export class FileComparatorModule { }
