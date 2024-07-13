import LayoutConst from "@/shared/constants/LayoutConst";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import React, {Fragment} from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import QuickAddForm from "@/pages/proxy/bulk-create/_components/QuickAddForm";
import LoadingButton from "@/shared/layout-components/buttons/loading-button";
import {ProxyFomData} from "@/pages/proxy/create/_components/CreateForm";
import BulkCreateForm from "@/pages/proxy/bulk-create/_components/BulkCreateForm";
import ProxyService from "@/services/proxy.service";
import {useRouter} from "next/router";
import {toast} from "react-toastify";

const BulkCreate = () => {

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const [proxies, setProxies] = React.useState<ProxyFomData[]>([])

  const [loading, setLoading] = React.useState(false)

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const router = useRouter()

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const handleCreate = () => {
    setLoading(true);
    ProxyService.bulkCreate(proxies)
      .then((data) => {
        toast.success("Proxies created successfully")
        // Redirect to proxy list
        router.push(PathConst.PROXY.LIST)
          .then(() => {
          })
      })
      .catch((error) => {
        toast.error("Failed to create proxies")
      })
      .finally(() => {
        setLoading(false);
      })
  }

  return (
    <Fragment>
      <Seo title={"Create Bulk Proxies"}/>
      <PageHeader
        currentPage={"Create Bulk Proxies"}
        activePage={"Proxies"}
        mainPage={"Create Bulk Proxies"}
        activePageLink={PathConst.PROXY.LIST}
      />

      <QuickAddForm
        setProxies={setProxies}
        disabled={loading}
      />

      <FullWidthLayout>
        <div className="box-header justify-between">
          <div className="box-title">
            Proxies
          </div>
        </div>

        <div className="box-body">
          <BulkCreateForm
            proxies={proxies}
            disabled={loading}
          />
        </div>

        <div className="box-footer">
          <LoadingButton
            loading={loading}
            label={"Create Proxies"}
            onClick={handleCreate}
            className="ti-btn-primary btn-wave ms-auto float-right"
          />
        </div>

      </FullWidthLayout>

    </Fragment>
  )
}

BulkCreate.layout = LayoutConst.CONTENT

export default BulkCreate
