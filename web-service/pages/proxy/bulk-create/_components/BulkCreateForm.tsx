import Accordion from "@/shared/layout-components/accordions/accordion";
import CreateForm, {ProxyFomData} from "@/pages/proxy/create/_components/CreateForm";

interface BulkCreateFormProps {
  proxies: ProxyFomData[]

}

export default function BulkCreateForm({
                                         proxies
                                       }: BulkCreateFormProps) {
  return (
    <div className="hs-accordion-group">
      {proxies.map((proxy, index) => (
        <Accordion
          key={index}
          title={`${proxy.host}:${proxy.port}:${proxy.username}:${proxy.password}`}
        >
          <CreateForm
            data={proxy}
            setData={() => {
            }}
          />
        </Accordion>
      ))}
    </div>
  )
}
