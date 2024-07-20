import React from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import {ProxyFomData} from "@/pages/proxy/create/_components/CreateForm";
import ProxyType from "@/shared/constants/ProxyType";
import USelect, {Option} from "@/shared/layout-components/input/u-select";
import ProxyLocation from "@/shared/constants/ProxyLocation";

interface QuickAddFormProps {
  setProxies: (proxies: ProxyFomData[]) => void;
  disabled?: boolean;
  typeOptions: Option[];
  shopOptions: Option[];
  locationOptions: Option[];
}

export default function QuickAddForm({
                                       setProxies,
                                       disabled,
                                       typeOptions,
                                       locationOptions,
                                       shopOptions
                                     }: QuickAddFormProps) {

  const [data, setData] = React.useState("")

  const [format, setFormat] = React.useState("host:port:username:password")

  const [shopId, setShopId] = React.useState("")

  const [location, setLocation] = React.useState(ProxyLocation.US)

  const [type, setType] = React.useState(ProxyType.HTTP)

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const onDataChange = (value: string) => {
    setData(value)

    // Split the data and create the proxy object
    const proxies = [] as ProxyFomData[];
    value.split("\n").forEach((line) => {
      const [host, port, username, password] = line.split(":")
      proxies.push({
        host: host,
        port: Number(port),
        username: username,
        password: password,
        createdAt: new Date(),
        expiredAt: new Date(),
        type: type ?? ProxyType.HTTP,
        shopId: shopId,
        location: location
      })
    })

    setProxies(proxies)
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
            <USelect
              label="Type"
              options={typeOptions}
              onChange={(value) => setType(value)}
              disabled={disabled}
              value={type}
            />
          </div>

          <div className="md:col-span-6 col-span-12">
            <USelect
              label="Shop"
              options={shopOptions}
              onChange={(value) => setShopId(value)}
              disabled={disabled}
            />
          </div>

          <div className="md:col-span-6 col-span-12">
            <USelect
              label="Location"
              options={locationOptions}
              onChange={(value) => setLocation(value)}
              disabled={disabled}
              value={location}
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

          <div className="col-span-12">
            <label htmlFor="text-area" className="form-label">Proxies</label>
            <textarea
              className="form-control"
              rows={10}
              value={data}
              onChange={(e) => onDataChange(e.target.value)}
              disabled={disabled}
            ></textarea>
          </div>

        </div>
      </div>
    </FullWidthLayout>
  )
}
