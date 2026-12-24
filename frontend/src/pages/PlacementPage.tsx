function PlacementPage() {
  return (
    <div>
        <div className='flex flex-between h-[calc(100vh-130px)] overflow-hidden'>
            <div className='flex-1 grid grid-rows-3 items-start bg-gray-200 p-10 rounded-r-2xl'>
                <h2 className="text-center text-2xl text-[#4D4D4D]">Paramètres de placements</h2>
                <div className="flex flex-col gap-2">
                    <label htmlFor="" className="flex flex-col text-center mx-20">
                        <p>Nom du placement</p>
                        <input type="text" name="" id="" className="border-2 border-gray-500 rounded-md px-2" placeholder="R50/BUT2"/>
                    </label>
                    <label htmlFor="" className="flex flex-col text-center mx-30">
                        <p>Salle</p>
                        <smart-drop-down-list selection-mode="checkBox" placeholder="" className="amenities-dropdown placement-dropdown max-w-full">
                            <smart-list-item value="1">R46-47</smart-list-item>
                            <smart-list-item value="2">R50</smart-list-item>
                            <smart-list-item value="3">108</smart-list-item>
                            <smart-list-item value="3">109</smart-list-item>
                            <smart-list-item value="3">112</smart-list-item>
                            <smart-list-item value="3">205</smart-list-item>
                            <smart-list-item value="3">207</smart-list-item>
                        </smart-drop-down-list>
                    </label>
                    <label htmlFor="" className="flex flex-col text-center mx-30">
                        <p>Promotion</p>
                        <smart-drop-down-list selection-mode="checkBox" placeholder="" className="amenities-dropdown placement-dropdown max-w-full">
                            <smart-list-item value="1">BUT 1</smart-list-item>
                            <smart-list-item value="2">BUT 2</smart-list-item>
                            <smart-list-item value="3">BUT 3</smart-list-item>
                        </smart-drop-down-list>
                    </label>
                </div>
                <div>
                    <label htmlFor="" className="flex justify-center gap-5">
                        Separer les élèves d'un même groupe : 
                        <input type="checkbox" name="" id="" />
                    </label>
                    <label htmlFor="" className="flex justify-center gap-5">
                        Condition n°2 : 
                        <input type="checkbox" name="" id="" />
                    </label>
                    <label htmlFor="" className="flex justify-center gap-5">
                        Condition n°3 : 
                        <input type="checkbox" name="" id="" />
                    </label>
                    <label htmlFor="" className="flex justify-center gap-5">
                        Condition n°4 : 
                        <input type="checkbox" name="" id="" />
                    </label>
                    <label htmlFor="" className="flex justify-center gap-5">
                        Condition n°5 : 
                        <input type="checkbox" name="" id="" />
                    </label>
                </div> 
                <div className="flex justify-center gap-10">
                    <button className="border-2 border-gray-400 bg-gray-100 px-15 py-2 rounded-md hover:bg-gray-200">Générer</button>
                    <button className="border-2 border-gray-400 bg-gray-100 px-15 py-2 rounded-md hover:bg-gray-200">Aperçu</button>
                </div>
                
            </div>
            <div className='flex flex-3 flex-col min-w-0 min-h-0 p-5'>

            </div>
        </div>
    </div>
  )
}

export default PlacementPage
