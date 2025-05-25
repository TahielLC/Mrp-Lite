// src/app/data-package-list.ts
export interface DataPackageList<T> {
  status: number;
  message: string;
  data: T[];
}
