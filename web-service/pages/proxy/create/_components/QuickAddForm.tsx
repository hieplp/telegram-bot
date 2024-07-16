import React from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import {ProxyFomData} from "@/pages/proxy/create/_components/CreateForm";

interface QuickAddFormProps {
  updateForm: (newProxy: ProxyFomData) => void;
  disabled?: boolean;
}

export default function QuickAddForm({
                                       updateForm,
                                       disabled
                                     }: QuickAddFormProps) {

  const [data, setData] = React.useState("")

  const [format, setFormat] = React.useState("host:port:username:password")

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const onDataChange = (value: string) => {
    setData(value)
    const [host, port, username, password] = value.split(":")
    updateForm({
      host,
      port: Number(port),
      username,
      password,
    })
  }
  return (
    <FullWidthLayout>
      <div className="box-header justify-between">
        <div className="box-title">
          Quick Add
        </div>
      </div>

      <div className="box-body">
        <div className="grid grid-cols-12 sm:gap-3 mb-4">
          <div className="md:col-span-6 col-span-12">
            <label htmlFor="quickAdd" className="form-label">
              Data
            </label>
            <input
              name="quickAdd"
              type="text"
              className="form-control"
              placeholder="host:port:username:password"
              value={data}
              onChange={(e) => onDataChange(e.target.value)}
              disabled={disabled}
            />
          </div>

          <div className="md:col-span-6 col-span-12">
            <label htmlFor="quickAddFormat" className="form-label">
              Format
            </label>
            <input
              name="quickAddFormat"
              type="text"
              className="form-control"
              placeholder="host:port:username:password"
              value={format}
              onChange={(e) => setFormat(e.target.value)}
              disabled={disabled}
            />
          </div>
        </div>
      </div>
    </FullWidthLayout>
  )
}
