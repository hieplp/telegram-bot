import React, {useMemo} from "react";
import GroupType from "@/shared/constants/GroupType";
import USelect from "@/shared/layout-components/input/u-select";

export interface GroupFormData {
  name: string,
  description: string,
  type: string,
  status?: string,
}

interface CreateFormProps {
  data: GroupFormData,
  setData: (form: any) => void,
  disabled?: boolean,
}

export default function CreateForm({
                                     data,
                                     setData,
                                     disabled
                                   }: CreateFormProps) {

  const typeOptions = useMemo(() => {
    return Object.values(GroupType).map((value) => ({value: value, label: value}))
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
          placeholder="Asia 1"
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

    </div>
  )
}
