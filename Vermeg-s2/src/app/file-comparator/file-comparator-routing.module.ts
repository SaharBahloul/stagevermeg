import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { FileComparatorComponent } from './file-comparator.component';

const routes: Routes = [
  {
    path: '',
    component: FileComparatorComponent
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class FileComparatorRoutingModule { }
