import React from "react";
import USelect, {Option} from "@/shared/layout-components/input/u-select";

export interface ProfileFormData {
  phoneNumber: string,
  description?: string,
  fa2Code?: string,
  proxyId?: string,
  groupId?: string,
  shopId?: string,
  location?: string,
  type: string,
  status?: string
}

interface CreateFormProps {
  data: ProfileFormData,
  setData: (form: any) => void,
  disabled?: boolean,
  proxyOptions: Option[],
  groupOptions: Option[],
  shopOptions: Option[],
  typeOptions: Option[],
  locationOptions: Option[]
}

export default function CreateForm({
                                     data,
                                     setData,
                                     disabled,
                                     proxyOptions,
                                     groupOptions,
                                     shopOptions,
                                     typeOptions,
                                     locationOptions
                                   }: CreateFormProps) {
  const updateData = (key: string, value: any) => {
    setData({
      ...data,
      [key]: value
    })
  }

  return (
    <div className="grid grid-cols-12 sm:gap-3 mb-4">

      <div className="col-span-12">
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

      <div className="col-span-12">
        <label htmlFor="fa2Code" className="form-label">
          2FA Code
        </label>
        <input
          name="fa2Code"
          type="text"
          className="form-control"
          placeholder="123456"
          value={data.fa2Code}
          onChange={(e) => updateData("fa2Code", e.target.value)}
          disabled={disabled}
        />
      </div>

      <div className="md:col-span-6 col-span-12">
        <USelect
          label="Type"
          options={typeOptions}
          value={data.type}
          defaultValue={typeOptions[0]}
          onChange={(value) => updateData("type", value)}
          disabled={disabled}
        />
      </div>

      <div className="md:col-span-6 col-span-12">
        <USelect
          label="Group"
          value={data.groupId}
          options={groupOptions}
          onChange={(value) => updateData("groupId", value)}
          disabled={disabled}
        />
      </div>

      <div className="md:col-span-6 col-span-12">
        <USelect
          label="Proxy"
          value={data.proxyId}
          options={proxyOptions}
          onChange={(value) => updateData("proxyId", value)}
          disabled={disabled}
        />
      </div>

      <div className="md:col-span-6 col-span-12">
        <USelect
          label="Shop"
          value={data.shopId}
          options={shopOptions}
          onChange={(value) => updateData("shopId", value)}
          disabled={disabled}
        />
      </div>

      <div className="md:col-span-6 col-span-12">
        <USelect
          label="Location"
          value={data.location}
          options={locationOptions}
          onChange={(value) => updateData("location", value)}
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
