import React from "react";
import PasswordInput from "@/shared/layout-components/input/password-input";
import UDatePicker from "@/shared/layout-components/input/u-date-picker";
import USelect, {Option} from "@/shared/layout-components/input/u-select";


export interface ProxyFomData {
  host: string;
  port: number;
  username: string;
  password: string;
  type?: string;
  createdAt?: Date;
  expiredAt?: Date;
  shopId?: string;
  location?: string;
  status?: string;
}

interface CreateFormProps {
  data: ProxyFomData,
  setData: (form: any) => void,
  disabled?: boolean,
  shopOptions: Option[],
  typeOptions: Option[],
  locationOptions: Option[]
}

export default function CreateForm({
                                     data,
                                     setData,
                                     disabled,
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

  // const typeOptions = useMemo(() => {
  //   return Object.values(ProxyType).map((value) => ({value: value, label: value}))
  // }, [])
  //
  // const locationOptions = useMemo(() => {
  //   return Object.values(ProxyLocation).map((value) => ({value: value, label: value}))
  // }, [])

  return (
    <div className="grid grid-cols-12 sm:gap-3 mb-4">
      <div className="md:col-span-6 col-span-12">
        <label htmlFor="host" className="form-label">
          Host
        </label>
        <input
          name={"host"}
          type="text"
          className="form-control"
          placeholder="172.1.1.1"
          value={data.host}
          onChange={(e) => updateData("host", e.target.value)}
          disabled={disabled}
        />
      </div>

      <div className="md:col-span-6 col-span-12">
        <label htmlFor="port" className="form-label">
          Port
        </label>
        <input
          name="port"
          type="number"
          className="form-control"
          placeholder="8080"
          value={data.port}
          onChange={(e) => updateData("port", e.target.value)}
          disabled={disabled}
        />
      </div>

      <div className="md:col-span-6 col-span-12">
        <label htmlFor="username" className="form-label">
          Username
        </label>
        <input
          name="username"
          type="text"
          className="form-control"
          placeholder="admin"
          value={data.username}
          onChange={(e) => updateData("username", e.target.value)}
          disabled={disabled}
        />
      </div>

      <div className="md:col-span-6 col-span-12">
        <PasswordInput
          label={"Password"}
          value={data.password}
          onChange={(value) => updateData("password", value)}
          disabled={disabled}
        />
      </div>

      <div className="md:col-span-6 col-span-12">
        <UDatePicker
          label="Created At"
          value={data.createdAt}
          onChange={(date) => updateData("createdAt", date)}
          disabled={disabled}
        />
      </div>

      <div className="md:col-span-6 col-span-12">
        <UDatePicker
          label="Expired At"
          value={data.expiredAt}
          onChange={(date) => updateData("expiredAt", date)}
          disabled={disabled}
        />
      </div>

      <div className="md:col-span-6 col-span-12">
        <USelect
          label="Type"
          options={typeOptions}
          onChange={(value) => updateData("type", value)}
          disabled={disabled}
          value={data.type}
        />
      </div>

      <div className="md:col-span-6 col-span-12">
        <USelect
          label="Shop"
          options={shopOptions}
          onChange={(value) => updateData("shopId", value)}
          disabled={disabled}
          value={data.shopId}
        />
      </div>

      <div className="md:col-span-6 col-span-12">
        <USelect
          label="Location"
          options={locationOptions}
          onChange={(value) => updateData("location", value)}
          disabled={disabled}
          value={data.location}
          defaultValue={locationOptions[0]}
        />
      </div>

    </div>
  )
}
