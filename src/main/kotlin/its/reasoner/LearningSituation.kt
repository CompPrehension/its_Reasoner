package its.reasoner

import its.model.DomainSolvingModel
import its.model.definition.DomainModel
import its.model.definition.types.Obj
import its.model.expressions.ExpressionTypes

/**
 * Описание текущей учебной ситуации
 * @param domainModel описание предметной области текущей ситуации
 * @param decisionTreeVariables имена и значения известных переменных дерева решений
 */
open class LearningSituation private constructor(
    val domainModel: DomainModel,
    val decisionTreeVariables: MutableMap<String, Obj>,
    /** Дополнительная информация о модели решения, в т.ч. для поддержки работы субинтерпретаторов */
    val solvingContext: DomainSolvingModel?,
    val expressionTypes: ExpressionTypes,
) {
    @JvmOverloads
    constructor(
        domainModel: DomainModel,
        decisionTreeVariables: MutableMap<String, Obj> = collectDecisionTreeVariables(domainModel),
        solvingContext: DomainSolvingModel? = null,
    ) : this(domainModel, decisionTreeVariables, solvingContext, solvingContext?.expressionTypes ?: ExpressionTypes.EMPTY)

    constructor(model: DomainSolvingModel) : this(model.domainModel, solvingContext = model)

    constructor(domainModel: DomainModel, expressionTypes: ExpressionTypes) :
        this(domainModel, collectDecisionTreeVariables(domainModel), null, expressionTypes)

    fun copyForEvaluation(variables: MutableMap<String, Obj> = decisionTreeVariables.toMutableMap()) =
        LearningSituation(domainModel.copy(), variables, solvingContext, expressionTypes)

    companion object _static{
        @JvmStatic
        fun collectDecisionTreeVariables(domain: DomainModel): MutableMap<String, Obj> {
            return domain.variables.associateTo(LinkedHashMap()) { it.name to Obj(it.valueObjectName) }
        }
    }
}
