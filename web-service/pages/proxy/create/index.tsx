import Seo from "@/shared/layout-components/seo/seo";
import React, {Fragment} from "react";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import LayoutConst from "@/shared/constants/LayoutConst";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import PasswordInput from "@/shared/layout-components/input/password-input";
import UDatePicker from "@/shared/layout-components/input/u-date-picker";

const ProxyCreate = () => {

  const [data, setData] = React.useState({
    host: "",
    port: "",
    username: "",
    password: "",
    createdAt: new Date(),
    expiredAt: new Date()
  })

  const updateData = (key: string, value: any) => {
    setData({
      ...data,
      [key]: value
    })
  }


  return (
    <Fragment>
      <Seo title={"Create Proxy"}/>
      <PageHeader
        currentPage={"Create Proxy"}
        activePage={"Proxies"}
        mainPage={"Create Proxy"}
      />

      <FullWidthLayout>
        <div className="box-header justify-between">
          <div className="box-title">
            Proxy
          </div>
        </div>

        <div className="box-body">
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
              />
            </div>

            <div className="md:col-span-6 col-span-12">
              <PasswordInput
                label={"Password"}
                value={data.password}
                onChange={(value) => updateData("password", value)}
              />
            </div>

            <div className="md:col-span-6 col-span-12">
              <UDatePicker
                label="Created At"
                value={data.createdAt}
                onChange={(date) => updateData("createdAt", date)}
              />
            </div>

            <div className="md:col-span-6 col-span-12">
              <UDatePicker
                label="Expired At"
                value={data.expiredAt}
                onChange={(date) => updateData("expiredAt", date)}
              />
            </div>

          </div>
        </div>

        <div className="box-footer">
          <button
            type="button"
            className="ti-btn ti-btn-primary btn-wave ms-auto float-right">
            Create Proxy
          </button>
        </div>

      </FullWidthLayout>
    </Fragment>
  )
}

ProxyCreate.layout = LayoutConst.CONTENT

export default ProxyCreate
