import React, {useMemo} from "react";
import ProfileType from "@/shared/constants/ProfileType";
import USelect from "@/shared/layout-components/input/u-select";

export interface ProfileFormData {
  phoneNumber: string,
  description?: string,
  proxyId: string,
  groupId: string,
  shopId: string,
  type: string,
}

interface CreateFormProps {
  data: ProfileFormData,
  setData: (form: any) => void,
  disabled?: boolean,
  proxyOptions: any,
  groupOptions: any,
  shopOptions: any,
}

export default function CreateForm({
                                     data,
                                     setData,
                                     disabled,
                                     proxyOptions,
                                     groupOptions,
                                     shopOptions
                                   }: CreateFormProps) {

  const typeOptions = useMemo(() => {
    return Object.values(ProfileType).map((value) => ({value: value, label: value}))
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
          Phone Number
        </label>
        <input
          name="name"
          type="text"
          className="form-control"
          placeholder="1234567890"
          value={data.phoneNumber}
          onChange={(e) => updateData("phoneNumber", e.target.value)}
          disabled={disabled}
        />
      </div>

      <div className="md:col-span-6 col-span-12">
        <USelect
          label="Type"
          options={typeOptions}
          defaultValue={typeOptions[0]}
          onChange={(value) => updateData("type", value)}
          disabled={disabled}
        />
      </div>

      <div className="md:col-span-6 col-span-12">
        <USelect
          label="Group"
          options={groupOptions}
          onChange={(value) => updateData("groupId", value)}
          disabled={disabled}
        />
      </div>

      <div className="md:col-span-6 col-span-12">
        <USelect
          label="Proxy"
          options={proxyOptions}
          onChange={(value) => updateData("proxyId", value)}
          disabled={disabled}
        />
      </div>

      <div className="md:col-span-6 col-span-12">
        <USelect
          label="Shop"
          options={shopOptions}
          onChange={(value) => updateData("shopId", value)}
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
