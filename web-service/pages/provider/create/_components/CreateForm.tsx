import React, {useMemo} from "react";
import ProviderType from "@/shared/constants/ProviderType";
import USelect from "@/shared/layout-components/input/u-select";

export interface ProviderFomData {
  name: string;
  link: string;
  type: string;
  description: string;
  providerId: string;
  status?: string;
}

interface CreateFormProps {
  data: ProviderFomData,
  setData: (form: any) => void,
  disabled?: boolean,
}

export default function CreateForm({
                                     data,
                                     setData,
                                     disabled
                                   }: CreateFormProps) {

  const typeOptions = useMemo(() => {
    return Object.values(ProviderType).map((value) => ({value: value, label: value}))
  }, [])

  const updateData = (key: string, value: any) => {
    setData({
      ...data,
      [key]: value
    })
  }

  return (
    <div className="grid grid-cols-12 sm:gap-3 mb-4">
      <div className="md:col-span-6 col-span-12">
        <label htmlFor="name" className="form-label">
          Name
        </label>
        <input
          name="name"
          type="text"
          className="form-control"
          placeholder="hieplp"
          value={data.name}
          onChange={(e) => updateData("name", e.target.value)}
          disabled={disabled}
        />
      </div>

      <div className="md:col-span-6 col-span-12">
        <USelect
          label="Type"
          options={typeOptions}
          value={data.type}
          onChange={(value) => updateData("type", value)}
          disabled={disabled}
        />
      </div>

      <div className="col-span-12">
        <label htmlFor="description" className="form-label">Description</label>
        <textarea
          name="description"
          className="form-control"
          rows={5}
          value={data.description}
          onChange={(e) => updateData("description", e.target.value)}
          disabled={disabled}
        ></textarea>
      </div>

      <div className="col-span-12">
        <label htmlFor="link" className="form-label">Link</label>
        <textarea
          name="link"
          className="form-control"
          rows={5}
          value={data.link}
          onChange={(e) => updateData("link", e.target.value)}
          disabled={disabled}
        ></textarea>
      </div>

    </div>
  )
}
