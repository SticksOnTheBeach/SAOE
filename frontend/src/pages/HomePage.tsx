
function HomePage() {
  return (
    <div className="flex min-h-[calc(100vh-64px)] justify-center ">
      <div className="flex flex-col text-center gap-10">

        <div className="flex flex-col text-center gap-2 pt-5">
          <h1 className="text-5xl text-[#B51621]">BIENVENUE SUR SAOE</h1>
          <h2 className="text-3xl text-[#B51621]">Le système de génération de plan de classe</h2>
        </div> 

        <div className="bg-gray-100 rounded-md">
          <h2 className="text-2xl">Plans de classe récents</h2>
          <div className="flex flex-between">
            <div className="cursor-pointer group flex items-center justify-center aspect-[4/3] min-w-0 overflow-hidden p-4 rounded-4xl bg-gray-200 hover:bg-gray-300">
              <div className="w-full min-w-0">
                <p className="text-2xl 2xl:text-4xl truncate text-center text-[#4D4D4D] select-none">Placement 1</p>
                <div className="flex justify-center mt-3 2xl:mt-6 gap-2 visible md:invisible md:group-hover:visible md:group-focus-within:visible">
                  <img src="/pen.svg" alt="Modifier" title="Modifier" className="w-12 h-12 2xl:w-15 2xl:h-15 shrink-0 object-contain bg-gray-400 p-2 2xl:p-3 rounded-md hover:bg-gray-500"/>
                  <img src="/duplicate.svg" alt={`Dupliquer la salle`} title="Dupliquer la salle" className="w-12 h-12 2xl:w-15 2xl:h-15 shrink-0 object-contain bg-gray-400 p-2 2xl:p-3 rounded-md hover:bg-gray-500"/>
                  <img src="/trash.svg" alt="Supprimer" title="Supprimer" className='w-12 h-12 2xl:w-15 2xl:h-15 shrink-0 object-contain bg-gray-400 p-2 2xl:p-3 rounded-md hover:bg-gray-500'/>
                </div>
              </div>
            </div>
            <div>Placement 2</div>
            <div>Placement 3</div>
            <div>Placement 4</div>
            <div>Placement 5</div>
            <div>Placement 6</div>
          </div>
        </div>
      </div>

    </div>
  )
}
export default HomePage
