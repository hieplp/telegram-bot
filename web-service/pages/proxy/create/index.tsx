import Seo from "@/shared/layout-components/seo/seo";
import React, {Fragment} from "react";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import LayoutConst from "@/shared/constants/LayoutConst";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import LoadingButton from "@/shared/layout-components/buttons/loading-button";
import QuickAddForm from "@/pages/proxy/create/_components/QuickAddForm";
import CreateForm, {ProxyFomData} from "@/pages/proxy/create/_components/CreateForm";
import PathConst from "@/shared/constants/PathConst";

const ProxyCreate = () => {

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  const [data, setData] = React.useState<ProxyFomData>({
    host: "",
    port: 0,
    username: "",
    password: "",
    createdAt: new Date(),
    expiredAt: new Date()
  })


  const [loading, setLoading] = React.useState(false)

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const handleCreate = () => {
    setLoading(true);
  }

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  return (
    <Fragment>
      <Seo title={"Create Proxy"}/>
      <PageHeader
        currentPage={"Create Proxy"}
        activePage={"Proxies"}
        mainPage={"Create Proxy"}
        activePageLink={PathConst.PROXY.LIST}
      />

      <QuickAddForm
        updateForm={(newProxy) => setData({
          ...data,
          ...newProxy
        })}
      />

      <FullWidthLayout>
        <div className="box-header justify-between">
          <div className="box-title">
            Proxy
          </div>
        </div>

        <div className="box-body">
          <CreateForm
            data={data}
            setData={setData}
          />
        </div>

        <div className="box-footer">
          <LoadingButton
            loading={loading}
            label={"Create Proxy"}
            onClick={handleCreate}
            className="ti-btn-primary btn-wave ms-auto float-right"
          />
        </div>

      </FullWidthLayout>
    </Fragment>
  )
}

ProxyCreate.layout = LayoutConst.CONTENT

export default ProxyCreate
