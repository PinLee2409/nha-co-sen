import { PawTrail } from "@/components/art/Doodles";
import Faq from "@/components/home/Faq";
import Gallery from "@/components/home/Gallery";
import Hero from "@/components/home/Hero";
import Services from "@/components/home/Services";
import Steps from "@/components/home/Steps";
import WhyUs from "@/components/home/WhyUs";
import SiteFooter from "@/components/layout/SiteFooter";
import SiteHeader from "@/components/layout/SiteHeader";

export default function Home() {
  return (
    <>
      <SiteHeader />
      <main>
        <Hero />
        <Services />
        <WhyUs />
        <PawTrail />
        <Steps />
        <Gallery />
        <PawTrail />
        <Faq />
      </main>
      <SiteFooter />
    </>
  );
}
