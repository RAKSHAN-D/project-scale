const addressFields = [
  { name: 'houseNumber', label: 'House number' },
  { name: 'street', label: 'Street' },
  { name: 'area', label: 'Area' },
  { name: 'city', label: 'City' },
  { name: 'district', label: 'District' },
  { name: 'state', label: 'State' },
  { name: 'pincode', label: 'Pincode' },
  { name: 'addressType', label: 'Address type' },
  { name: 'verified', label: 'Verification status' },
]

const educationFields = [
  { name: 'highestQualification', label: 'Highest qualification' },
  { name: 'specialization', label: 'Specialization' },
  { name: 'institution', label: 'Institution' },
  { name: 'graduationYear', label: 'Graduation year' },
]

export const coldDataSections = [
  { type: 'ADDRESS_RECORD', title: 'Address', fields: addressFields },
  { type: 'EDUCATION_RECORD', title: 'Education', fields: educationFields },
  { type: 'FAMILY_RECORD', title: 'Family', fields: null },
] as const
