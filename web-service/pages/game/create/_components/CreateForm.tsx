import USelect, {Option} from "@/shared/layout-components/input/u-select";
import React from "react";

export interface GameFormData {
  name: string;
  description?: string;
  type: string;
  refLink: string;
  durationInSecs: number;
  additionalInfo?: object;
  status?: string;
  botPeer?: string;
  botUrl?: string;
  botRef?: string;
  queryIdType?: string;
  fileConfigName?: string;
}

interface CreateFormProps {
  data: GameFormData;
  setData: (form: any) => void;
  disabled?: boolean;
  typeOptions: Option[];
}

export default function CreateForm({
                                     data,
                                     setData,
                                     disabled,
                                     typeOptions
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
          Name
        </label>
        <input
          name="name"
          type="text"
          className="form-control"
          placeholder="Hamster Combat"
          value={data.name}
          onChange={(e) => updateData("name", e.target.value)}
          disabled={disabled}
        />
      </div>

      <div className="md:col-span-6 col-span-12">
        <USelect
          label="Type"
          value={data.type}
          options={typeOptions}
          onChange={(value) => updateData("type", value)}
          disabled={disabled}
        />
      </div>

      <div className="md:col-span-6 col-span-12">
        <label htmlFor="durationInSecs" className="form-label">
          Duration (in seconds)
        </label>
        <input
          name="durationInSecs"
          type="number"
          className="form-control"
          placeholder="Hamster Combat"
          value={data.durationInSecs}
          onChange={(e) => updateData("durationInSecs", e.target.value)}
          disabled={disabled}
        />
      </div>

      <div className="md:col-span-6 col-span-12">
        <label htmlFor="fileConfigName" className="form-label">
          Configuration File Name
        </label>
        <input
          name="fileConfigName"
          type="text"
          className="form-control"
          placeholder="config.json"
          value={data.fileConfigName}
          onChange={(e) => updateData("fileConfigName", e.target.value)}
          disabled={disabled}
        />
      </div>

      <div className="col-span-12">
        <label htmlFor="refLink" className="form-label">Reference Link</label>
        <textarea
          name="refLink"
          className="form-control"
          rows={2}
          value={data.refLink}
          onChange={(e) => updateData("refLink", e.target.value)}
          disabled={disabled}
        ></textarea>
      </div>

      <div className="col-span-12">
        <label htmlFor="description" className="form-label">Description</label>
        <textarea
          name="description"
          className="form-control"
          rows={4}
          value={data.description}
          onChange={(e) => updateData("description", e.target.value)}
          disabled={disabled}
        ></textarea>
      </div>

    </div>
  )
}
